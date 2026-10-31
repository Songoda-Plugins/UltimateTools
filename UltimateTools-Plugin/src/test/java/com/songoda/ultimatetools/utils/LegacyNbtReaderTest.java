package com.songoda.ultimatetools.utils;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.zip.GZIPOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyNbtReaderTest {

    @Test
    void readsTagsFromTheCustomDataComponent() throws IOException {
        byte[] item = item(out -> {
            string(out, "id", "minecraft:diamond_pickaxe");
            out.writeByte(3);
            out.writeUTF("count");
            out.writeInt(1);
            compound(out, "components", components -> {
                components.writeByte(3);
                components.writeUTF("minecraft:damage");
                components.writeInt(12);
                // A list of compounds ahead of the data, to prove unrelated tags are skipped correctly.
                components.writeByte(9);
                components.writeUTF("minecraft:lore");
                components.writeByte(10);
                components.writeInt(1);
                string(components, "text", "Vein Miner");
                components.writeByte(2);
                components.writeUTF("some_short");
                components.writeShort(99);
                components.writeByte(0);
                compound(components, "minecraft:custom_data", data -> {
                    string(data, "UTE", "VEIN_MINER;BLAST");
                    string(data, "RLL", "world:10:64:-5");
                    data.writeByte(12);
                    data.writeUTF("SomeLongs");
                    data.writeInt(2);
                    data.writeLong(1L);
                    data.writeLong(2L);
                });
            });
            out.writeByte(3);
            out.writeUTF("DataVersion");
            out.writeInt(3839);
        });

        Map<String, String> strings = LegacyNbtReader.readCustomStrings(item);
        assertEquals("VEIN_MINER;BLAST", strings.get("UTE"));
        assertEquals("world:10:64:-5", strings.get("RLL"));
        assertEquals(2, strings.size());
    }

    @Test
    void ignoresStringsOutsideTheCustomDataComponent() throws IOException {
        byte[] item = item(out -> {
            string(out, "id", "minecraft:diamond_pickaxe");
            compound(out, "tag", tag -> string(tag, "UTE", "BLAST"));
        });

        assertTrue(LegacyNbtReader.readCustomStrings(item).isEmpty());
    }

    @Test
    void returnsNothingForItemsWithoutCustomTagsOrBrokenData() throws IOException {
        byte[] plain = item(out -> string(out, "id", "minecraft:stone"));
        assertTrue(LegacyNbtReader.readCustomStrings(plain).isEmpty());
        assertTrue(LegacyNbtReader.readCustomStrings(new byte[]{1, 2, 3}).isEmpty());
    }

    private interface Body {
        void write(DataOutputStream out) throws IOException;
    }

    private static byte[] item(Body body) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(new GZIPOutputStream(bytes))) {
            out.writeByte(10);
            out.writeUTF("");
            body.write(out);
            out.writeByte(0);
        }
        return bytes.toByteArray();
    }

    private static void compound(DataOutputStream out, String name, Body body) throws IOException {
        out.writeByte(10);
        out.writeUTF(name);
        body.write(out);
        out.writeByte(0);
    }

    private static void string(DataOutputStream out, String name, String value) throws IOException {
        out.writeByte(8);
        out.writeUTF(name);
        out.writeUTF(value);
    }
}
