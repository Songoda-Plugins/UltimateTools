package com.songoda.ultimatetools.listener;

import com.songoda.core.text.lang.Lang;
import com.songoda.core.vinject.annotation.RegisterListener;
import com.songoda.ultimatetools.api.enchant.ToolEnchant;
import com.songoda.ultimatetools.api.event.ToolEnchantApplyEvent;
import com.songoda.ultimatetools.api.manager.EnchantManager;
import net.vortexdevelopment.vinject.annotation.Inject;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCreativeEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * Event listener applying tool enchant books that are dropped onto a tool in an inventory.
 */
@RegisterListener
public class BookApplyListener implements Listener {

    @Inject
    private EnchantManager enchantManager;

    @EventHandler(ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        boolean creative = event instanceof InventoryCreativeEvent;
        if (!creative && event.getClick() != ClickType.LEFT && event.getClick() != ClickType.RIGHT) {
            return;
        }

        ItemStack book = event.getCursor();
        ItemStack tool = event.getCurrentItem();
        if (book == null || book.getType() != Material.ENCHANTED_BOOK
                || tool == null || tool.getType().isAir() || tool.getType() == Material.ENCHANTED_BOOK) {
            return;
        }

        List<ToolEnchant> bookEnchants = this.enchantManager.getEnchants(book);
        if (bookEnchants.isEmpty()) {
            return;
        }

        // Creative inventory clicks are client-authoritative and cannot be edited safely,
        // so the player is told why nothing happened instead.
        if (creative) {
            for (ToolEnchant enchant : bookEnchants) {
                if (enchant.isApplicable(tool.getType())) {
                    Lang.send(player, "Event.Apply.Creative");
                    return;
                }
            }
            return;
        }

        ItemStack enchantedTool = tool.clone();
        boolean applied = false;
        for (ToolEnchant enchant : bookEnchants) {
            if (!enchant.isApplicable(enchantedTool.getType()) || this.enchantManager.hasEnchant(enchantedTool, enchant)) {
                continue;
            }

            ToolEnchantApplyEvent applyEvent = new ToolEnchantApplyEvent(player, enchantedTool, enchant);
            Bukkit.getPluginManager().callEvent(applyEvent);
            if (applyEvent.isCancelled()) {
                continue;
            }

            applied |= this.enchantManager.applyEnchant(enchantedTool, enchant);
        }

        // The book stays on the cursor when nothing was applied.
        if (!applied) {
            return;
        }

        event.setCancelled(true);
        event.setCurrentItem(enchantedTool);

        ItemStack remainingBooks = book.clone();
        remainingBooks.setAmount(book.getAmount() - 1);
        player.setItemOnCursor(remainingBooks.getAmount() > 0 ? remainingBooks : null);
    }
}
