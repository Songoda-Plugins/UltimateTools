package com.songoda.ultimatetools.manager;

import com.songoda.core.SongodaPlugin;
import com.songoda.core.compatibility.EnchantmentResolver;
import com.songoda.core.compatibility.folia.SchedulerUtils;
import com.songoda.ultimatetools.utils.ChestLink;
import com.songoda.ultimatetools.utils.ToolWear;
import net.vortexdevelopment.vinject.annotation.Inject;
import net.vortexdevelopment.vinject.annotation.component.Component;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;

/**
 * Service breaking the additional blocks an enchant removes around the block a player mined.
 *
 * <p>Every extra block is checked against protection plugins, must be in a loaded chunk owned by
 * the current region, and wears the tool like a normal break without ever destroying it.
 * Drops go to the tool's linked Remote Loot chest when it has one.
 */
@Component
public class ExtraBlockBreaker {

    private final ThreadLocal<Boolean> breakingExtraBlocks = ThreadLocal.withInitial(() -> false);

    @Inject
    private RemoteLootManager remoteLootManager;

    /**
     * Breaks the matching blocks in a cube on behalf of a player.
     * Must be called on the region that owns the origin block.
     *
     * @param player      The player mining
     * @param tool        The tool in the player's main hand
     * @param origin      The block the player broke; it is never touched because the server breaks it itself
     * @param centerX     The cube center X
     * @param centerY     The cube center Y
     * @param centerZ     The cube center Z
     * @param radius      The cube radius in blocks, so the cube spans {@code radius * 2 + 1} blocks per side
     * @param shouldBreak The filter deciding which blocks in the cube are broken
     * @return The number of extra blocks broken
     */
    public int breakCube(@NotNull Player player,
                         @NotNull ItemStack tool,
                         @NotNull Block origin,
                         int centerX,
                         int centerY,
                         int centerZ,
                         int radius,
                         @NotNull Predicate<Block> shouldBreak) {
        if (this.breakingExtraBlocks.get()
                || !SongodaPlugin.getInstance().getHookRegistry().canBreak(player, origin.getLocation())) {
            return 0;
        }

        this.breakingExtraBlocks.set(true);
        try {
            return breakCubeBlocks(player, tool, origin, centerX, centerY, centerZ, radius, shouldBreak);
        } finally {
            this.breakingExtraBlocks.remove();
        }
    }

    private int breakCubeBlocks(Player player,
                               ItemStack tool,
                               Block origin,
                               int centerX,
                               int centerY,
                               int centerZ,
                               int radius,
                               Predicate<Block> shouldBreak) {
        boolean creative = player.getGameMode() == GameMode.CREATIVE;
        ItemMeta meta = tool.getItemMeta();
        boolean takesWear = !creative && meta instanceof Damageable && !meta.isUnbreakable();
        int budget = takesWear
                ? ToolWear.budget(tool.getType().getMaxDurability(), ((Damageable) meta).getDamage())
                : Integer.MAX_VALUE;
        int unbreakingLevel = takesWear ? unbreakingLevel(tool) : 0;
        Random random = ThreadLocalRandom.current();
        ChestLink link = creative ? null : this.remoteLootManager.getActiveLink(tool);
        List<ItemStack> routedDrops = new ArrayList<>();

        World world = origin.getWorld();
        int broken = 0;
        int wear = 0;
        scan:
        for (int x = centerX - radius; x <= centerX + radius; x++) {
            for (int y = centerY - radius; y <= centerY + radius; y++) {
                for (int z = centerZ - radius; z <= centerZ + radius; z++) {
                    if (x == origin.getX() && y == origin.getY() && z == origin.getZ()) {
                        continue;
                    }
                    if (wear >= budget) {
                        break scan;
                    }
                    if (y < world.getMinHeight() || y >= world.getMaxHeight() || !world.isChunkLoaded(x >> 4, z >> 4)) {
                        continue;
                    }

                    Block block = world.getBlockAt(x, y, z);
                    // On Folia the cube can straddle a region border; blocks owned by another region are left alone.
                    if (!SchedulerUtils.isOwnedByCurrentRegion(block)
                            || !shouldBreak.test(block)
                            || !SongodaPlugin.getInstance().getHookRegistry().canBreak(player, block.getLocation())) {
                        continue;
                    }

                    Material type = block.getType();
                    BlockBreakEvent breakEvent = new BlockBreakEvent(block, player);
                    Bukkit.getPluginManager().callEvent(breakEvent);
                    if (breakEvent.isCancelled() || block.getType() != type) {
                        continue;
                    }

                    if (creative || !breakEvent.isDropItems()) {
                        block.setType(Material.AIR);
                    } else if (link != null && this.remoteLootManager.isRoutable(block.getType())) {
                        routedDrops.addAll(block.getDrops(tool, player));
                        block.setType(Material.AIR);
                    } else {
                        block.breakNaturally(tool);
                    }
                    broken++;

                    if (takesWear && ToolWear.takesDamage(unbreakingLevel, random)) {
                        wear++;
                    }
                }
            }
        }

        if (link != null) {
            this.remoteLootManager.deliver(link, routedDrops, origin.getLocation().add(0.5, 0.5, 0.5));
        }

        if (wear > 0) {
            Damageable damageable = (Damageable) meta;
            damageable.setDamage(damageable.getDamage() + wear);
            tool.setItemMeta(meta);
            player.getInventory().setItemInMainHand(tool);
        }
        return broken;
    }

    private static int unbreakingLevel(ItemStack tool) {
        Enchantment unbreaking = EnchantmentResolver.resolve(NamespacedKey.minecraft("unbreaking"));
        return unbreaking != null ? tool.getEnchantmentLevel(unbreaking) : 0;
    }
}
