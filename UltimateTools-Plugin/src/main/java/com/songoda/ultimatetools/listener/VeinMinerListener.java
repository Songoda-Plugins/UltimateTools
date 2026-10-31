package com.songoda.ultimatetools.listener;

import com.songoda.core.vinject.annotation.RegisterListener;
import com.songoda.ultimatetools.api.manager.EnchantManager;
import com.songoda.ultimatetools.enchant.BuiltInEnchant;
import com.songoda.ultimatetools.manager.ExtraBlockBreaker;
import net.vortexdevelopment.vinject.annotation.Inject;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;

import java.util.EnumSet;
import java.util.Set;

/**
 * Event listener for the Vein Miner enchant: breaking an ore also breaks the same ore around it.
 */
@RegisterListener
public class VeinMinerListener implements Listener {

    private static final int RADIUS = 3;
    private static final Set<Material> ORES = findOres();

    @Inject
    private EnchantManager enchantManager;

    @Inject
    private ExtraBlockBreaker extraBlockBreaker;

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Block origin = event.getBlock();
        Material ore = origin.getType();
        if (!ORES.contains(ore)) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack tool = player.getInventory().getItemInMainHand();
        if (!BuiltInEnchant.VEIN_MINER.isApplicable(tool.getType())
                || !this.enchantManager.hasEnchant(tool, BuiltInEnchant.VEIN_MINER)) {
            return;
        }

        this.extraBlockBreaker.breakCube(player, tool, origin,
                origin.getX(), origin.getY(), origin.getZ(), RADIUS,
                block -> block.getType() == ore);
    }

    private static Set<Material> findOres() {
        Set<Material> ores = EnumSet.noneOf(Material.class);
        for (Material material : Material.values()) {
            if (material.isLegacy() || !material.isBlock()) {
                continue;
            }
            // Name based so ores added in newer Minecraft versions are picked up automatically.
            if (material.name().endsWith("_ORE") || material.name().equals("ANCIENT_DEBRIS")) {
                ores.add(material);
            }
        }
        return ores;
    }
}
