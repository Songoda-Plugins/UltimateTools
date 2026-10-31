package com.songoda.ultimatetools.utils;

import java.util.Random;

/**
 * Durability maths for enchants that break more than one block per swing.
 */
public final class ToolWear {

    private ToolWear() {
    }

    /**
     * Calculates how much extra damage a tool can take before it would break.
     * One point is held back for the block the player actually broke, which the server damages itself.
     *
     * @param maxDurability The tool's maximum durability, 0 or less for items that cannot be damaged
     * @param currentDamage The damage already on the tool
     * @return The remaining damage budget, never negative
     */
    public static int budget(int maxDurability, int currentDamage) {
        if (maxDurability <= 0) {
            return Integer.MAX_VALUE;
        }
        return Math.max(0, maxDurability - currentDamage - 1);
    }

    /**
     * Rolls whether one block break damages the tool, following the vanilla Unbreaking chance.
     *
     * @param unbreakingLevel The Unbreaking level on the tool, 0 for none
     * @param random          The random source
     * @return True if the tool takes one point of damage
     */
    public static boolean takesDamage(int unbreakingLevel, Random random) {
        return unbreakingLevel <= 0 || random.nextInt(unbreakingLevel + 1) == 0;
    }
}
