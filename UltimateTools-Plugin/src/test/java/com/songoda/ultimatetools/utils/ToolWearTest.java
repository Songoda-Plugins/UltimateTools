package com.songoda.ultimatetools.utils;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ToolWearTest {

    @Test
    void budgetHoldsBackOnePointForTheOriginBlock() {
        assertEquals(1560, ToolWear.budget(1561, 0));
        assertEquals(9, ToolWear.budget(1561, 1551));
    }

    @Test
    void budgetIsZeroWhenTheNextHitBreaksTheTool() {
        assertEquals(0, ToolWear.budget(1561, 1560));
        assertEquals(0, ToolWear.budget(1561, 1561));
    }

    @Test
    void budgetIsUnlimitedForItemsWithoutDurability() {
        assertEquals(Integer.MAX_VALUE, ToolWear.budget(0, 0));
    }

    @Test
    void toolWithoutUnbreakingAlwaysTakesDamage() {
        Random random = new Random(1);
        for (int i = 0; i < 100; i++) {
            assertTrue(ToolWear.takesDamage(0, random));
        }
    }

    @Test
    void unbreakingThreeTakesDamageAboutAQuarterOfTheTime() {
        Random random = new Random(42);
        int damaged = 0;
        for (int i = 0; i < 10_000; i++) {
            if (ToolWear.takesDamage(3, random)) {
                damaged++;
            }
        }
        assertTrue(damaged > 2_300 && damaged < 2_700, "damaged " + damaged + " of 10000");
    }
}
