package com.songoda.ultimatetools.enchant;

import com.songoda.core.text.lang.Lang;
import net.vortexdevelopment.vinject.config.yaml.YamlConfig;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BuiltInEnchantLanguageTest {

    @Test
    void bundledNamesMatchTheDefaultsForEveryStableId() throws IOException, ReflectiveOperationException {
        try (InputStream resource = Objects.requireNonNull(getClass().getResourceAsStream("/lang.yml"))) {
            YamlConfig defaults = YamlConfig.load(new String(resource.readAllBytes(), StandardCharsets.UTF_8));
            withLanguage(defaults, () -> {
                assertEquals("Multi Tool", BuiltInEnchant.MULTI_TOOL.getDisplayName());
                assertEquals("Remote Loot", BuiltInEnchant.REMOTE_LOOT.getDisplayName());
                assertEquals("Blast", BuiltInEnchant.BLAST.getDisplayName());
                assertEquals("Vein Miner", BuiltInEnchant.VEIN_MINER.getDisplayName());
                for (BuiltInEnchant enchant : BuiltInEnchant.values()) {
                    assertEquals(enchant.getDisplayName(), defaults.getString("Enchant Names." + enchant.getId()));
                }
            });
        }
    }

    @Test
    void readsFrenchLabelsAndFallsBackForBlankOrMissingNames() throws ReflectiveOperationException {
        withLanguage(YamlConfig.load("""
                Enchant Names:
                  REMOTE_LOOT: "Butin à distance"
                  BLAST: "   "
                  VEIN_MINER: "Mineur de filons"
                """), () -> {
            assertEquals("Butin à distance", BuiltInEnchant.REMOTE_LOOT.getDisplayName());
            assertEquals("Mineur de filons", BuiltInEnchant.VEIN_MINER.getDisplayName());
            assertEquals("Blast", BuiltInEnchant.BLAST.getDisplayName());
            assertEquals("Multi Tool", BuiltInEnchant.MULTI_TOOL.getDisplayName());
            assertEquals("VEIN_MINER", BuiltInEnchant.VEIN_MINER.getId());
        });
    }

    private static void withLanguage(YamlConfig language, Runnable assertions) throws ReflectiveOperationException {
        Field lang = Lang.class.getDeclaredField("lang");
        Field initialized = Lang.class.getDeclaredField("initialized");
        lang.setAccessible(true);
        initialized.setAccessible(true);
        Object previous = lang.get(null);
        boolean wasInitialized = initialized.getBoolean(null);
        try {
            lang.set(null, language);
            initialized.setBoolean(null, true);
            assertions.run();
        } finally {
            lang.set(null, previous);
            initialized.setBoolean(null, wasInitialized);
        }
    }
}
