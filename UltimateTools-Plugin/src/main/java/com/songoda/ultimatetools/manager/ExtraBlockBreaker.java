package com.songoda.ultimatetools.manager;

import com.songoda.core.SongodaPlugin;
import com.songoda.core.compatibility.folia.SchedulerUtils;
import com.songoda.ultimatetools.utils.ToolWear;
import net.vortexdevelopment.vinject.annotation.component.Component;
import org.bukkit.GameMode;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import java.util.function.Predicate;

/**
 * Service breaking the additional blocks an enchant removes around the block a player mined.
 *
 * <p>Every extra block is checked against protection plugins, must be in a loaded chunk owned by
 * the current region, and breaks through the normal player path for drops, experience, and wear.
 */
@Component
public class ExtraBlockBreaker {

    private final ThreadLocal<Boolean> breakingExtraBlocks = ThreadLocal.withInitial(() -> false);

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
                || !SchedulerUtils.isOwnedByCurrentRegion(player, origin)
                || !SongodaPlugin.getInstance().getHookRegistry().canBreak(player, origin.getLocation())) {
            return 0;
        }

        this.breakingExtraBlocks.set(true);
        try {
            return breakCubeBlocks(player, tool, origin, centerX, centerY, centerZ, radius, block ->
                    // A Folia region boundary can intersect the cube.
                    SchedulerUtils.isOwnedByCurrentRegion(block) && shouldBreak.test(block)
                            && SongodaPlugin.getInstance().getHookRegistry().canBreak(player, block.getLocation()));
        } finally {
            this.breakingExtraBlocks.remove();
        }
    }

    static int breakCubeBlocks(Player player,
                              ItemStack tool,
                              Block origin,
                              int centerX,
                              int centerY,
                              int centerZ,
                              int radius,
                              Predicate<Block> shouldBreak) {
        PlayerInventory inventory = player.getInventory();
        int slot = inventory.getHeldItemSlot();
        World world = origin.getWorld();
        int broken = 0;
        for (int x = centerX - radius; x <= centerX + radius; x++) {
            for (int y = centerY - radius; y <= centerY + radius; y++) {
                for (int z = centerZ - radius; z <= centerZ + radius; z++) {
                    if (x == origin.getX() && y == origin.getY() && z == origin.getZ()) {
                        continue;
                    }
                    if (y < world.getMinHeight() || y >= world.getMaxHeight() || !world.isChunkLoaded(x >> 4, z >> 4)) {
                        continue;
                    }

                    Block block = world.getBlockAt(x, y, z);
                    if (!shouldBreak.test(block)) {
                        continue;
                    }

                    ItemStack currentTool = inventory.getItemInMainHand();
                    if (slot != inventory.getHeldItemSlot() || currentTool.getType() != tool.getType()
                            || !hasSpareDurability(currentTool, player.getGameMode())) {
                        return broken;
                    }

                    // Use the server's real break path so protection, custom drops, XP and Remote Loot all see it.
                    if (player.breakBlock(block)) {
                        broken++;
                    }
                }
            }
        }
        return broken;
    }

    private static boolean hasSpareDurability(ItemStack tool, GameMode gameMode) {
        if (gameMode == GameMode.CREATIVE) {
            return true;
        }

        ItemMeta meta = tool.getItemMeta();
        return !(meta instanceof Damageable damageable) || meta.isUnbreakable()
                || ToolWear.budget(tool.getType().getMaxDurability(), damageable.getDamage()) > 0;
    }
}
