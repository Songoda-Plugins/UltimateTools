package com.songoda.ultimatetools.utils;

import org.bukkit.block.BlockFace;
import org.jetbrains.annotations.NotNull;

/**
 * Resolves which way a Blast tool digs from where the player is looking.
 */
public final class BlastDirection {

    private static final float VERTICAL_PITCH = 60.0F;

    private BlastDirection() {
    }

    /**
     * Gets the direction a player is facing, preferring up or down when looking steeply.
     *
     * @param yaw   The player's yaw in degrees, in any range
     * @param pitch The player's pitch in degrees, negative when looking up
     * @return One of the six axis-aligned block faces
     */
    public static @NotNull BlockFace facing(float yaw, float pitch) {
        if (pitch < -VERTICAL_PITCH) {
            return BlockFace.UP;
        }
        if (pitch > VERTICAL_PITCH) {
            return BlockFace.DOWN;
        }

        float normalized = ((yaw % 360.0F) + 360.0F) % 360.0F;
        if (normalized >= 315.0F || normalized < 45.0F) {
            return BlockFace.SOUTH;
        }
        if (normalized < 135.0F) {
            return BlockFace.WEST;
        }
        if (normalized < 225.0F) {
            return BlockFace.NORTH;
        }
        return BlockFace.EAST;
    }
}
