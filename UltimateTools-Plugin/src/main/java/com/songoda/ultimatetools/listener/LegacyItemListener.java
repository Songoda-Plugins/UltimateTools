package com.songoda.ultimatetools.listener;

import com.songoda.core.vinject.annotation.RegisterListener;
import com.songoda.ultimatetools.manager.LegacyItemConverter;
import net.vortexdevelopment.vinject.annotation.Inject;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCreativeEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

/**
 * Event listener converting legacy enchanted items at the moments a player gets hold of them,
 * so every other listener only ever sees the current item data format.
 */
@RegisterListener
public class LegacyItemListener implements Listener {

    @Inject
    private LegacyItemConverter converter;

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        PlayerInventory inventory = event.getPlayer().getInventory();
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            ItemStack converted = this.converter.convert(inventory.getItem(slot));
            if (converted != null) {
                inventory.setItem(slot, converted);
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onItemHeld(PlayerItemHeldEvent event) {
        PlayerInventory inventory = event.getPlayer().getInventory();
        ItemStack converted = this.converter.convert(inventory.getItem(event.getNewSlot()));
        if (converted != null) {
            inventory.setItem(event.getNewSlot(), converted);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onSwapHands(PlayerSwapHandItemsEvent event) {
        ItemStack mainHand = this.converter.convert(event.getMainHandItem());
        if (mainHand != null) {
            event.setMainHandItem(mainHand);
        }

        ItemStack offHand = this.converter.convert(event.getOffHandItem());
        if (offHand != null) {
            event.setOffHandItem(offHand);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player)) {
            return;
        }

        ItemStack converted = this.converter.convert(event.getItem().getItemStack());
        if (converted != null) {
            event.getItem().setItemStack(converted);
        }
    }

    // Lowest priority so the book-apply listener already sees converted books and tools.
    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if (event instanceof InventoryCreativeEvent || !(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        ItemStack current = this.converter.convert(event.getCurrentItem());
        if (current != null) {
            event.setCurrentItem(current);
        }

        ItemStack cursor = this.converter.convert(event.getCursor());
        if (cursor != null) {
            player.setItemOnCursor(cursor);
        }
    }
}
