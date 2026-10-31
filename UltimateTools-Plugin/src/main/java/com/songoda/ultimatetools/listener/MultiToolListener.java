package com.songoda.ultimatetools.listener;

import com.songoda.core.compatibility.folia.SchedulerUtils;
import com.songoda.core.vinject.annotation.RegisterListener;
import com.songoda.ultimatetools.api.enchant.ToolType;
import com.songoda.ultimatetools.api.manager.EnchantManager;
import com.songoda.ultimatetools.enchant.BuiltInEnchant;
import net.vortexdevelopment.vinject.annotation.Inject;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Event listener for the Multi Tool enchant: the tool turns into the right type for the block being mined.
 */
@RegisterListener
public class MultiToolListener implements Listener {

    @Inject
    private EnchantManager enchantManager;

    // Runs after the Remote Loot chest link, which cancels the click it handles.
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (event.getAction() != Action.LEFT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND || block == null) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack tool = player.getInventory().getItemInMainHand();
        if (!BuiltInEnchant.MULTI_TOOL.isApplicable(tool.getType()) || !SchedulerUtils.isOwnedByCurrentRegion(block)) {
            return;
        }

        ToolType needed = neededTool(block.getType());
        if (needed == null) {
            return;
        }

        String swappedName = needed.convertMaterialName(tool.getType().name());
        Material swappedType = swappedName != null ? Material.getMaterial(swappedName) : null;
        if (swappedType == null || !this.enchantManager.hasEnchant(tool, BuiltInEnchant.MULTI_TOOL)) {
            return;
        }

        // A new stack with the old meta keeps enchants, damage and item data while taking the new type's defaults.
        ItemStack swapped = new ItemStack(swappedType, tool.getAmount());
        swapped.setItemMeta(tool.getItemMeta());
        player.getInventory().setItemInMainHand(swapped);
    }

    private static @Nullable ToolType neededTool(Material block) {
        if (Tag.MINEABLE_PICKAXE.isTagged(block)) {
            return ToolType.PICKAXE;
        }
        if (Tag.MINEABLE_AXE.isTagged(block)) {
            return ToolType.AXE;
        }
        if (Tag.MINEABLE_SHOVEL.isTagged(block)) {
            return ToolType.SHOVEL;
        }
        return null;
    }
}
