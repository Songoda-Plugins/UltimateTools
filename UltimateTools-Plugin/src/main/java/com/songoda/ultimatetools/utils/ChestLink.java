package com.songoda.ultimatetools.utils;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * The chest a Remote Loot tool sends its drops to.
 *
 * @param world The world name
 * @param x     The block X
 * @param y     The block Y
 * @param z     The block Z
 */
public record ChestLink(@NotNull String world, int x, int y, int z) {

    /**
     * Formats this link as the value stored on items.
     *
     * @return The link as {@code world:x:y:z}
     */
    public @NotNull String format() {
        return this.world + ":" + this.x + ":" + this.y + ":" + this.z;
    }

    /**
     * Parses a stored link.
     *
     * @param stored The stored value, may be null
     * @return The link, or null if the value is missing or malformed
     */
    public static @Nullable ChestLink parse(@Nullable String stored) {
        return parse(stored, false);
    }

    /**
     * Parses a link written by UltimateTools 3 and older, which wrote decimal points as {@code /}.
     *
     * @param stored The legacy value, may be null
     * @return The link, or null if the value is missing or malformed
     */
    public static @Nullable ChestLink parseLegacy(@Nullable String stored) {
        return parse(stored, true);
    }

    private static @Nullable ChestLink parse(@Nullable String stored, boolean legacy) {
        if (stored == null || stored.isEmpty()) {
            return null;
        }

        // Split from the right so a world name containing ':' still parses.
        int zStart = stored.lastIndexOf(':');
        int yStart = zStart > 0 ? stored.lastIndexOf(':', zStart - 1) : -1;
        int xStart = yStart > 0 ? stored.lastIndexOf(':', yStart - 1) : -1;
        if (xStart <= 0) {
            return null;
        }

        String world = stored.substring(0, xStart);
        try {
            if (legacy) {
                return new ChestLink(
                        world.replace('/', '.'),
                        legacyCoordinate(stored.substring(xStart + 1, yStart)),
                        legacyCoordinate(stored.substring(yStart + 1, zStart)),
                        legacyCoordinate(stored.substring(zStart + 1)));
            }
            return new ChestLink(
                    world,
                    Integer.parseInt(stored.substring(xStart + 1, yStart)),
                    Integer.parseInt(stored.substring(yStart + 1, zStart)),
                    Integer.parseInt(stored.substring(zStart + 1)));
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private static int legacyCoordinate(String value) {
        return (int) Math.floor(Double.parseDouble(value.replace('/', '.')));
    }
}
