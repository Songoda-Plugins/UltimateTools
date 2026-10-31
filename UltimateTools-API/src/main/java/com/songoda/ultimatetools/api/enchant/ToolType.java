package com.songoda.ultimatetools.api.enchant;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * The kinds of tool a tool enchant can be applied to.
 *
 * <p>Tools are matched by material name suffix, so tiers added in newer Minecraft
 * versions are recognised without a plugin update.
 */
public enum ToolType {
    SWORD("_SWORD"),
    AXE("_AXE"),
    PICKAXE("_PICKAXE"),
    SHOVEL("_SHOVEL");

    private static final ToolType[] VALUES = values();

    private final String suffix;

    ToolType(String suffix) {
        this.suffix = suffix;
    }

    /**
     * Checks if a material name belongs to this tool type.
     *
     * @param materialName The material name, for example {@code DIAMOND_PICKAXE}
     * @return True if the name is a tool of this type
     */
    public boolean matches(@NotNull String materialName) {
        return materialName.endsWith(this.suffix);
    }

    /**
     * Gets the material name of the same tool tier in this tool type.
     *
     * @param materialName The material name of a supported tool, for example {@code DIAMOND_PICKAXE}
     * @return The converted name, for example {@code DIAMOND_AXE}, or null if the name is not a
     *         supported tool or is already of this type
     */
    public @Nullable String convertMaterialName(@NotNull String materialName) {
        ToolType current = fromMaterialName(materialName);
        if (current == null || current == this) {
            return null;
        }
        return materialName.substring(0, materialName.length() - current.suffix.length()) + this.suffix;
    }

    /**
     * Resolves the tool type of a material name.
     *
     * @param materialName The material name
     * @return The tool type, or null if the name is not a supported tool
     */
    public static @Nullable ToolType fromMaterialName(@NotNull String materialName) {
        for (ToolType type : VALUES) {
            if (type.matches(materialName)) {
                return type;
            }
        }
        return null;
    }

    /**
     * Resolves the tool type of a material.
     *
     * @param material The material
     * @return The tool type, or null if the material is not a supported tool
     */
    public static @Nullable ToolType fromMaterial(@NotNull Material material) {
        return fromMaterialName(material.name());
    }
}
