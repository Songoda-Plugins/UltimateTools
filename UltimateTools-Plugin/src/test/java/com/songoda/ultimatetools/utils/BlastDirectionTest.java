package com.songoda.ultimatetools.utils;

import org.bukkit.block.BlockFace;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BlastDirectionTest {

    @Test
    void steepPitchWinsOverYaw() {
        assertEquals(BlockFace.UP, BlastDirection.facing(90.0F, -75.0F));
        assertEquals(BlockFace.DOWN, BlastDirection.facing(90.0F, 75.0F));
    }

    @Test
    void levelPitchUsesYaw() {
        assertEquals(BlockFace.SOUTH, BlastDirection.facing(0.0F, 0.0F));
        assertEquals(BlockFace.WEST, BlastDirection.facing(90.0F, 0.0F));
        assertEquals(BlockFace.NORTH, BlastDirection.facing(180.0F, 0.0F));
        assertEquals(BlockFace.EAST, BlastDirection.facing(270.0F, 0.0F));
    }

    @Test
    void negativeAndWrappedYawResolveTheSameWay() {
        assertEquals(BlockFace.EAST, BlastDirection.facing(-90.0F, 0.0F));
        assertEquals(BlockFace.NORTH, BlastDirection.facing(-180.0F, 0.0F));
        assertEquals(BlockFace.SOUTH, BlastDirection.facing(-30.0F, 0.0F));
        assertEquals(BlockFace.WEST, BlastDirection.facing(450.0F, 0.0F));
    }

    @Test
    void boundariesMatchTheLegacyQuadrants() {
        assertEquals(BlockFace.WEST, BlastDirection.facing(45.0F, 0.0F));
        assertEquals(BlockFace.SOUTH, BlastDirection.facing(44.9F, 0.0F));
        assertEquals(BlockFace.EAST, BlastDirection.facing(-45.1F, 0.0F));
        assertEquals(BlockFace.SOUTH, BlastDirection.facing(-45.0F, 0.0F));
        assertEquals(BlockFace.SOUTH, BlastDirection.facing(0.0F, 60.0F));
    }
}
