package com.songoda.ultimatetools.api.enchant;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

/**
 * A custom enchant that can be applied to tools.
 */
public interface ToolEnchant {

    /**
     * Gets the unique id stored on enchanted items, for example {@code VEIN_MINER}.
     *
     * @return The enchant id
     */
    @NotNull String getId();

    /**
     * Gets the name shown to players.
     *
     * @return The display name
     */
    @NotNull String getDisplayName();

    /**
     * Gets the tool types this enchant can be applied to.
     *
     * @return The applicable tool types
     */
    @NotNull Set<ToolType> getApplicableTools();

    /**
     * Checks if this enchant can be applied to a material.
     *
     * @param material The material to test
     * @return True if the material is an applicable tool
     */
    default boolean isApplicable(@NotNull Material material) {
        ToolType type = ToolType.fromMaterial(material);
        return type != null && getApplicableTools().contains(type);
    }
}
