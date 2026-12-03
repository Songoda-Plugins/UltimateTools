package com.songoda.ultimatetools.manager;

import com.songoda.core.compatibility.folia.SchedulerUtils;
import com.songoda.ultimatetools.UltimateTools;
import com.songoda.ultimatetools.api.UltimateToolsApi;
import com.songoda.ultimatetools.config.ToolsConfig;
import com.songoda.ultimatetools.enchant.BuiltInEnchant;
import com.songoda.ultimatetools.enchant.EnchantIds;
import com.songoda.ultimatetools.utils.ChestLink;
import net.vortexdevelopment.vinject.annotation.Inject;
import net.vortexdevelopment.vinject.annotation.component.Component;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Service linking Remote Loot tools to chests and delivering drops into the linked chest.
 */
@Component
public class RemoteLootManager {

    @Inject
    private UltimateTools plugin;

    @Inject
    private ToolsConfig config;

    /**
     * Gets the chest a tool sends its drops to.
     *
     * @param tool The tool to read
     * @return The linked chest, or null if the tool has no Remote Loot enchant or is not linked
     */
    public @Nullable ChestLink getActiveLink(@Nullable ItemStack tool) {
        if (tool == null || !tool.hasItemMeta() || !BuiltInEnchant.REMOTE_LOOT.isApplicable(tool.getType())) {
            return null;
        }

        PersistentDataContainer data = tool.getItemMeta().getPersistentDataContainer();
        String link = data.get(UltimateToolsApi.getREMOTE_LOOT_KEY(), PersistentDataType.STRING);
        if (link == null || !EnchantIds.decode(data.get(UltimateToolsApi.getENCHANTS_KEY(), PersistentDataType.STRING))
                .contains(BuiltInEnchant.REMOTE_LOOT.getId())) {
            return null;
        }
        return ChestLink.parse(link);
    }

    /**
     * Links a tool to a chest, or unlinks it if it is already linked to any chest.
     *
     * @param tool  The tool to modify
     * @param chest The chest block to link to
     * @return True if the tool is now linked, false if it was unlinked
     */
    public boolean toggleLink(@NotNull ItemStack tool, @NotNull Block chest) {
        ItemMeta meta = tool.getItemMeta();
        PersistentDataContainer data = meta.getPersistentDataContainer();
        boolean linked = !data.has(UltimateToolsApi.getREMOTE_LOOT_KEY(), PersistentDataType.STRING);
        if (linked) {
            ChestLink link = new ChestLink(chest.getWorld().getName(), chest.getX(), chest.getY(), chest.getZ());
            data.set(UltimateToolsApi.getREMOTE_LOOT_KEY(), PersistentDataType.STRING, link.format());
        } else {
            data.remove(UltimateToolsApi.getREMOTE_LOOT_KEY());
        }

        tool.setItemMeta(meta);
        return linked;
    }

    /**
     * Checks if the drops of a block may be sent to a linked chest.
     * Containers and blocks other plugins store data in keep their normal drops.
     *
     * @param block The block type being broken
     * @return True if the drops can be routed
     */
    public boolean isRoutable(@NotNull Material block) {
        return block != Material.CHEST
                && block != Material.SPAWNER
                && !Tag.SHULKER_BOXES.isTagged(block)
                && !this.config.getResolvedSyncTouchBlacklist().contains(block);
    }

    /**
     * Puts drops into a linked chest, loading its chunk if needed.
     * Anything that does not fit or cannot reach the linked chest drops at the fallback location.
     *
     * @param link     The linked chest
     * @param drops    The items to deliver
     * @param fallback Where undeliverable items drop
     */
    public void deliver(@NotNull ChestLink link, @NotNull Collection<ItemStack> drops, @NotNull Location fallback) {
        if (drops.isEmpty()) {
            return;
        }

        World world = Bukkit.getWorld(link.world());
        if (world == null) {
            dropAt(fallback, drops);
            return;
        }

        List<ItemStack> items = new ArrayList<>(drops);
        Location chest = new Location(world, link.x(), link.y(), link.z());
        int chunkX = link.x() >> 4;
        int chunkZ = link.z() >> 4;
        if (SchedulerUtils.isOwnedByCurrentRegion(chest) && world.isChunkLoaded(chunkX, chunkZ)) {
            dropAt(fallback, deposit(chest.getBlock(), items));
            return;
        }

        // The chest is usually far from where the player mines, so its chunk is loaded off-thread
        // and the deposit runs on the region that owns it.
        afterChunkLoad(world.getChunkAtAsync(chunkX, chunkZ), () ->
                SchedulerUtils.runLocationTask(this.plugin, chest, () -> {
                    if (!world.isChunkLoaded(chunkX, chunkZ)) {
                        dropAt(fallback, items);
                        return;
                    }
                    dropAt(fallback, deposit(chest.getBlock(), items));
                }), () -> dropAt(fallback, items));
    }

    static CompletableFuture<Void> afterChunkLoad(CompletableFuture<Chunk> chunkLoad, Runnable loaded, Runnable unavailable) {
        return chunkLoad.handle((chunk, failure) -> {
            // Recover only before the destination task can put any items into the chest.
            if (failure != null || chunk == null) {
                unavailable.run();
            } else {
                loaded.run();
            }
            return null;
        });
    }

    private List<ItemStack> deposit(Block block, List<ItemStack> items) {
        if (block.getType() != Material.CHEST || !(block.getState(false) instanceof Chest chest)) {
            return items;
        }

        // On Folia the other half of a double chest can belong to another region, so only this half is filled.
        Inventory inventory = SchedulerUtils.isFolia() ? chest.getBlockInventory() : chest.getInventory();
        return deposit(inventory, items);
    }

    static List<ItemStack> deposit(Inventory inventory, List<ItemStack> items) {
        List<ItemStack> leftover = new ArrayList<>();
        for (ItemStack item : items) {
            leftover.addAll(inventory.addItem(item).values());
        }
        return leftover;
    }

    private void dropAt(Location location, Collection<ItemStack> items) {
        if (items.isEmpty() || location.getWorld() == null) {
            return;
        }

        if (SchedulerUtils.isOwnedByCurrentRegion(location)) {
            dropNow(location, items);
            return;
        }
        SchedulerUtils.runLocationTask(this.plugin, location, () -> dropNow(location, items));
    }

    private static void dropNow(Location location, Collection<ItemStack> items) {
        for (ItemStack item : items) {
            location.getWorld().dropItemNaturally(location, item);
        }
    }
}
