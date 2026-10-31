package com.songoda.ultimatetools.utils;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.GZIPInputStream;

/**
 * Reads the custom tags UltimateTools 3 and older stored on items through NBT-API.
 *
 * <p>Those tags sit outside Bukkit's persistent data container, so they are read from the item's
 * serialized form. Only compounds and strings are kept; every other tag type is skipped.
 */
public final class LegacyNbtReader {

    private static final int TAG_END = 0;
    private static final int TAG_BYTE = 1;
    private static final int TAG_SHORT = 2;
    private static final int TAG_INT = 3;
    private static final int TAG_LONG = 4;
    private static final int TAG_FLOAT = 5;
    private static final int TAG_DOUBLE = 6;
    private static final int TAG_BYTE_ARRAY = 7;
    private static final int TAG_STRING = 8;
    private static final int TAG_LIST = 9;
    private static final int TAG_COMPOUND = 10;
    private static final int TAG_INT_ARRAY = 11;
    private static final int TAG_LONG_ARRAY = 12;

    private LegacyNbtReader() {
    }

    /**
     * Finds the custom string tags on a serialized item.
     * The server moves old item tags into the {@code minecraft:custom_data} component when it
     * upgrades an item, so that is where they are read from.
     *
     * @param serializedItem The gzip-compressed NBT from {@code ItemStack#serializeAsBytes()}
     * @return The custom string tags by name, empty if there are none or the data cannot be read
     */
    public static @NotNull Map<String, String> readCustomStrings(byte @NotNull [] serializedItem) {
        Map<String, Object> root;
        try (DataInputStream in = new DataInputStream(new GZIPInputStream(new ByteArrayInputStream(serializedItem)))) {
            if (in.readUnsignedByte() != TAG_COMPOUND) {
                return Map.of();
            }
            in.readUTF();
            root = readCompound(in);
        } catch (IOException exception) {
            return Map.of();
        }

        Map<String, String> strings = new HashMap<>();
        collectStrings(compound(compound(root, "components"), "minecraft:custom_data"), strings);
        return strings;
    }

    private static void collectStrings(@Nullable Map<String, Object> compound, Map<String, String> target) {
        if (compound == null) {
            return;
        }
        for (Map.Entry<String, Object> entry : compound.entrySet()) {
            if (entry.getValue() instanceof String value) {
                target.put(entry.getKey(), value);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static @Nullable Map<String, Object> compound(@Nullable Map<String, Object> parent, String name) {
        return parent != null && parent.get(name) instanceof Map<?, ?> child ? (Map<String, Object>) child : null;
    }

    private static Map<String, Object> readCompound(DataInputStream in) throws IOException {
        Map<String, Object> values = new HashMap<>();
        int type;
        while ((type = in.readUnsignedByte()) != TAG_END) {
            String name = in.readUTF();
            Object value = readPayload(in, type);
            if (value != null) {
                values.put(name, value);
            }
        }
        return values;
    }

    private static @Nullable Object readPayload(DataInputStream in, int type) throws IOException {
        switch (type) {
            case TAG_BYTE -> skipFully(in, 1);
            case TAG_SHORT -> skipFully(in, 2);
            case TAG_INT, TAG_FLOAT -> skipFully(in, 4);
            case TAG_LONG, TAG_DOUBLE -> skipFully(in, 8);
            case TAG_BYTE_ARRAY -> skipFully(in, in.readInt());
            case TAG_INT_ARRAY -> skipFully(in, in.readInt() * 4L);
            case TAG_LONG_ARRAY -> skipFully(in, in.readInt() * 8L);
            case TAG_STRING -> {
                return in.readUTF();
            }
            case TAG_COMPOUND -> {
                return readCompound(in);
            }
            case TAG_LIST -> {
                int elementType = in.readUnsignedByte();
                int length = in.readInt();
                for (int i = 0; i < length; i++) {
                    readPayload(in, elementType);
                }
            }
            default -> throw new IOException("Unknown NBT tag type " + type);
        }
        return null;
    }

    private static void skipFully(DataInputStream in, long bytes) throws IOException {
        long remaining = bytes;
        while (remaining > 0) {
            long skipped = in.skip(remaining);
            if (skipped <= 0) {
                in.readByte();
                skipped = 1;
            }
            remaining -= skipped;
        }
    }
}
