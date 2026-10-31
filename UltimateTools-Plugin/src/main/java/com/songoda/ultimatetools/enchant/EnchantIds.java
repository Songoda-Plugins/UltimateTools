package com.songoda.ultimatetools.enchant;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Encodes and decodes the enchant id list stored on items.
 */
public final class EnchantIds {

    private static final char SEPARATOR = ';';

    private EnchantIds() {
    }

    /**
     * Normalizes user or stored input into an enchant id.
     *
     * @param id The raw id, for example {@code vein miner}
     * @return The normalized id, for example {@code VEIN_MINER}
     */
    public static @NotNull String normalize(@NotNull String id) {
        return id.trim().toUpperCase(Locale.ROOT).replace(' ', '_');
    }

    /**
     * Splits stored item data into enchant ids.
     *
     * @param stored The stored value, may be null
     * @return The ids in stored order, without blanks
     */
    public static @NotNull List<String> decode(@Nullable String stored) {
        List<String> ids = new ArrayList<>();
        if (stored == null || stored.isEmpty()) {
            return ids;
        }

        int start = 0;
        for (int i = 0; i <= stored.length(); i++) {
            if (i == stored.length() || stored.charAt(i) == SEPARATOR) {
                if (i > start) {
                    ids.add(stored.substring(start, i));
                }
                start = i + 1;
            }
        }
        return ids;
    }

    /**
     * Joins enchant ids into the value stored on items.
     *
     * @param ids The enchant ids
     * @return The stored value
     */
    public static @NotNull String encode(@NotNull List<String> ids) {
        return String.join(String.valueOf(SEPARATOR), ids);
    }
}
