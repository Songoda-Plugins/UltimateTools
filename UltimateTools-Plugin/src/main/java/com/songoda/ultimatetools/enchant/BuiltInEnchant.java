package com.songoda.ultimatetools.enchant;

import com.songoda.ultimatetools.api.enchant.ToolEnchant;
import com.songoda.ultimatetools.api.enchant.ToolType;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * The tool enchants shipped with UltimateTools.
 * Ids match the legacy item data so existing tools keep their enchants.
 */
public enum BuiltInEnchant implements ToolEnchant {
    MULTI_TOOL("Multi Tool", ToolType.PICKAXE, ToolType.AXE, ToolType.SHOVEL),
    REMOTE_LOOT("Remote Loot", ToolType.SWORD, ToolType.AXE, ToolType.PICKAXE, ToolType.SHOVEL),
    BLAST("Blast", ToolType.PICKAXE, ToolType.SHOVEL),
    VEIN_MINER("Vein Miner", ToolType.PICKAXE);

    private final String displayName;
    private final Set<ToolType> applicableTools;

    BuiltInEnchant(String displayName, ToolType first, ToolType... rest) {
        this.displayName = displayName;
        this.applicableTools = Collections.unmodifiableSet(EnumSet.of(first, rest));
    }

    @Override
    public @NotNull String getId() {
        return name();
    }

    @Override
    public @NotNull String getDisplayName() {
        return this.displayName;
    }

    @Override
    public @NotNull Set<ToolType> getApplicableTools() {
        return this.applicableTools;
    }
}
