package com.songoda.ultimatetools.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ChestLinkTest {

    @Test
    void formatAndParseRoundTrip() {
        ChestLink link = new ChestLink("world_nether", -12, 64, 300);
        assertEquals("world_nether:-12:64:300", link.format());
        assertEquals(link, ChestLink.parse(link.format()));
    }

    @Test
    void parseKeepsColonsInTheWorldName() {
        assertEquals(new ChestLink("my:world", 1, 2, 3), ChestLink.parse("my:world:1:2:3"));
    }

    @Test
    void parseRejectsMalformedValues() {
        assertNull(ChestLink.parse(null));
        assertNull(ChestLink.parse(""));
        assertNull(ChestLink.parse("world:1:2"));
        assertNull(ChestLink.parse("world:1:two:3"));
        assertNull(ChestLink.parse(":1:2:3"));
    }

    @Test
    void parseLegacyReadsWholeBlockCoordinates() {
        assertEquals(new ChestLink("world", 10, 64, -5), ChestLink.parseLegacy("world:10:64:-5"));
    }

    @Test
    void parseLegacyRestoresSlashEncodedDecimals() {
        assertEquals(new ChestLink("world", 10, 64, -6), ChestLink.parseLegacy("world:10/5:64:-5/5"));
        assertEquals(new ChestLink("skyblock.v2", 0, 70, 0), ChestLink.parseLegacy("skyblock/v2:0:70:0"));
    }
}
