package com.songoda.ultimatetools.listener;

import com.songoda.core.vinject.annotation.RegisterListener;
import com.songoda.ultimatetools.api.manager.EnchantManager;
import com.songoda.ultimatetools.config.ToolsConfig;
import com.songoda.ultimatetools.enchant.BuiltInEnchant;
import com.songoda.ultimatetools.manager.ExtraBlockBreaker;
import com.songoda.ultimatetools.utils.BlastDirection;
import net.vortexdevelopment.vinject.annotation.Inject;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Set;

/**
 * Event listener for the Blast enchant: breaking a block also clears a 3x3x3 cube behind it.
 */
@RegisterListener
public class BlastListener implements Listener {

    private static final int RADIUS = 1;

    @Inject
    private EnchantManager enchantManager;

    @Inject
    private ExtraBlockBreaker extraBlockBreaker;

    @Inject
    private ToolsConfig config;

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        ItemStack tool = player.getInventory().getItemInMainHand();
        if (!BuiltInEnchant.BLAST.isApplicable(tool.getType())
                || !this.enchantManager.hasEnchant(tool, BuiltInEnchant.BLAST)) {
            return;
        }

        // The cube sits one block past the broken block, in the direction the player is digging.
        Block origin = event.getBlock();
        Location eye = player.getLocation();
        BlockFace facing = BlastDirection.facing(eye.getYaw(), eye.getPitch());
        Set<Material> blacklist = this.config.getResolvedBlastBlacklist();

        this.extraBlockBreaker.breakCube(player, tool, origin,
                origin.getX() + facing.getModX(),
                origin.getY() + facing.getModY(),
                origin.getZ() + facing.getModZ(),
                RADIUS,
                block -> isBlastable(block, blacklist));
    }

    private static boolean isBlastable(Block block, Set<Material> blacklist) {
        Material type = block.getType();
        // Negative hardness marks unbreakable blocks such as bedrock and barriers.
        return !type.isAir()
                && !block.isLiquid()
                && type.getHardness() >= 0.0F
                && !blacklist.contains(type);
    }
}
