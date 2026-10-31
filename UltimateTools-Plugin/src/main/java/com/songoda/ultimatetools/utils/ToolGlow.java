package com.songoda.ultimatetools.utils;

import com.songoda.core.compatibility.EnchantmentResolver;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

/**
 * Gives enchanted tools the enchantment glint.
 *
 * <p>UltimateTools 3 and older faked the glint with a hidden Infinity 99 enchant on tools without
 * real enchants. That marker is replaced by the item's glint setting when an old item is converted.
 */
public final class ToolGlow {

    private static final int MARKER_LEVEL = 99;

    private ToolGlow() {
    }

    /**
     * Makes an item glow.
     *
     * @param meta The item meta to modify
     */
    public static void apply(@NotNull ItemMeta meta) {
        meta.setEnchantmentGlintOverride(true);
    }

    /**
     * Replaces the legacy hidden marker enchant with the glint setting.
     *
     * @param meta The item meta to modify
     * @return True if the item carried the marker and was changed
     */
    public static boolean upgradeMarker(@NotNull ItemMeta meta) {
        Enchantment marker = EnchantmentResolver.resolve(NamespacedKey.minecraft("infinity"));
        if (marker == null
                || meta.getEnchantLevel(marker) != MARKER_LEVEL
                || !meta.hasItemFlag(ItemFlag.HIDE_ENCHANTS)) {
            return false;
        }

        meta.removeEnchant(marker);
        meta.removeItemFlags(ItemFlag.HIDE_ENCHANTS);
        apply(meta);
        return true;
    }
}
