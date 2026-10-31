package com.songoda.ultimatetools.enchant;

import com.songoda.ultimatetools.api.enchant.ToolType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnchantIdsTest {

    @Test
    void normalizeMatchesLegacyLookup() {
        assertEquals("VEIN_MINER", EnchantIds.normalize("vein miner"));
        assertEquals("BLAST", EnchantIds.normalize(" Blast "));
    }

    @Test
    void decodeReadsLegacySemicolonFormat() {
        assertEquals(List.of("MULTI_TOOL", "BLAST"), EnchantIds.decode("MULTI_TOOL;BLAST"));
        assertEquals(List.of("BLAST"), EnchantIds.decode(";BLAST;;"));
        assertTrue(EnchantIds.decode(null).isEmpty());
        assertTrue(EnchantIds.decode("").isEmpty());
    }

    @Test
    void encodeRoundTrips() {
        List<String> ids = List.of("REMOTE_LOOT", "VEIN_MINER");
        assertEquals(ids, EnchantIds.decode(EnchantIds.encode(ids)));
    }

    @Test
    void toolTypeMatchesBySuffix() {
        assertEquals(ToolType.PICKAXE, ToolType.fromMaterialName("NETHERITE_PICKAXE"));
        assertEquals(ToolType.AXE, ToolType.fromMaterialName("WOODEN_AXE"));
        assertEquals(ToolType.SHOVEL, ToolType.fromMaterialName("COPPER_SHOVEL"));
        assertEquals(ToolType.SWORD, ToolType.fromMaterialName("GOLDEN_SWORD"));
        assertNull(ToolType.fromMaterialName("DIAMOND_HOE"));
        assertNull(ToolType.fromMaterialName("STONE"));
    }

    @Test
    void toolTypeConvertsNamesKeepingTheTier() {
        assertEquals("DIAMOND_AXE", ToolType.AXE.convertMaterialName("DIAMOND_PICKAXE"));
        assertEquals("WOODEN_PICKAXE", ToolType.PICKAXE.convertMaterialName("WOODEN_SHOVEL"));
        assertEquals("COPPER_SHOVEL", ToolType.SHOVEL.convertMaterialName("COPPER_AXE"));
        assertNull(ToolType.AXE.convertMaterialName("IRON_AXE"));
        assertNull(ToolType.AXE.convertMaterialName("STICK"));
    }
}
