package com.songoda.ultimatetools.listener;

import com.songoda.core.SongodaPlugin;
import com.songoda.core.compatibility.folia.SchedulerUtils;
import com.songoda.core.text.lang.Lang;
import com.songoda.core.vinject.annotation.RegisterListener;
import com.songoda.ultimatetools.api.manager.EnchantManager;
import com.songoda.ultimatetools.enchant.BuiltInEnchant;
import com.songoda.ultimatetools.manager.RemoteLootManager;
import com.songoda.ultimatetools.utils.ChestLink;
import net.vortexdevelopment.vinject.annotation.Inject;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Event listener for the Remote Loot enchant: links a tool to a chest and sends block and mob drops there.
 */
@RegisterListener
public class RemoteLootListener implements Listener {

    @Inject
    private EnchantManager enchantManager;

    @Inject
    private RemoteLootManager remoteLootManager;

    @EventHandler(ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        Player player = event.getPlayer();
        if (event.getAction() != Action.LEFT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND
                || block == null || player.isSneaking()) {
            return;
        }

        ItemStack tool = player.getInventory().getItemInMainHand();
        if (!BuiltInEnchant.REMOTE_LOOT.isApplicable(tool.getType())
                || !SchedulerUtils.isOwnedByCurrentRegion(block)
                || block.getType() != Material.CHEST
                || !this.enchantManager.hasEnchant(tool, BuiltInEnchant.REMOTE_LOOT)
                || !SongodaPlugin.getInstance().getHookRegistry().canInteract(player, block.getLocation())) {
            return;
        }

        boolean linked = this.remoteLootManager.toggleLink(tool, block);
        player.getInventory().setItemInMainHand(tool);
        Lang.send(player, linked ? "Event.Remote Loot.Link" : "Event.Remote Loot.Unlink");
        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockDrop(BlockDropItemEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();
        // Creative breaks drop nothing, so there is nothing to send.
        if (player.getGameMode() == GameMode.CREATIVE || event.getItems().isEmpty()
                || !this.remoteLootManager.isRoutable(event.getBlockState().getType())) {
            return;
        }

        ItemStack tool = player.getInventory().getItemInMainHand();
        ChestLink link = this.remoteLootManager.getActiveLink(tool);
        if (link == null) {
            return;
        }

        List<ItemStack> drops = new ArrayList<>();
        for (Item item : event.getItems()) {
            drops.add(item.getItemStack().clone());
        }
        event.getItems().clear();
        this.remoteLootManager.deliver(link, drops, block.getLocation().add(0.5, 0.5, 0.5));
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onEntityDeath(EntityDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        // On Folia the killer can be on another region, where their inventory must not be read.
        if (killer == null || event.getDrops().isEmpty() || !SchedulerUtils.isOwnedByCurrentRegion(killer)) {
            return;
        }

        ChestLink link = this.remoteLootManager.getActiveLink(killer.getInventory().getItemInMainHand());
        if (link == null) {
            return;
        }

        List<ItemStack> drops = new ArrayList<>(event.getDrops());
        event.getDrops().clear();
        this.remoteLootManager.deliver(link, drops, event.getEntity().getLocation());
    }
}
