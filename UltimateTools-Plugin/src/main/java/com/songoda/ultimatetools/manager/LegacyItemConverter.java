package com.songoda.ultimatetools.manager;

import com.songoda.ultimatetools.api.UltimateToolsApi;
import com.songoda.ultimatetools.api.enchant.ToolEnchant;
import com.songoda.ultimatetools.api.enchant.ToolType;
import com.songoda.ultimatetools.api.manager.EnchantManager;
import com.songoda.ultimatetools.enchant.EnchantIds;
import com.songoda.ultimatetools.utils.ChestLink;
import com.songoda.ultimatetools.utils.LegacyNbtReader;
import com.songoda.ultimatetools.utils.ToolGlow;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.vortexdevelopment.vinject.annotation.Inject;
import net.vortexdevelopment.vinject.annotation.component.Component;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Service converting items enchanted by UltimateTools 3 and older to the current item data format.
 *
 * <p>Old items keep their enchants in custom NBT tags: {@code UTE} for the enchant ids and
 * {@code RLL} for the Remote Loot chest. Converted items carry the same data in the persistent
 * data container, which is what the rest of the plugin reads.
 */
@Component
public class LegacyItemConverter {

    private static final String LEGACY_ENCHANTS_TAG = "UTE";
    private static final String LEGACY_REMOTE_LOOT_TAG = "RLL";

    @Inject
    private EnchantManager enchantManager;

    /**
     * Converts an item if it still uses the legacy format.
     *
     * @param item The item to check, may be null
     * @return A converted copy, or null if the item needs no conversion
     */
    public @Nullable ItemStack convert(@Nullable ItemStack item) {
        if (!mayBeLegacy(item)) {
            return null;
        }

        Map<String, String> legacy = LegacyNbtReader.readCustomStrings(item.serializeAsBytes());
        List<String> ids = new ArrayList<>();
        for (String id : EnchantIds.decode(legacy.get(LEGACY_ENCHANTS_TAG))) {
            String normalized = EnchantIds.normalize(id);
            if (!ids.contains(normalized)) {
                ids.add(normalized);
            }
        }
        if (ids.isEmpty()) {
            return null;
        }

        ItemStack converted = item.clone();
        ItemMeta meta = converted.getItemMeta();
        PersistentDataContainer data = meta.getPersistentDataContainer();
        data.set(UltimateToolsApi.getENCHANTS_KEY(), PersistentDataType.STRING, EnchantIds.encode(ids));

        ChestLink link = ChestLink.parseLegacy(legacy.get(LEGACY_REMOTE_LOOT_TAG));
        if (link != null) {
            data.set(UltimateToolsApi.getREMOTE_LOOT_KEY(), PersistentDataType.STRING, link.format());
        }

        ToolGlow.upgradeMarker(meta);
        converted.setItemMeta(meta);
        return converted;
    }

    /**
     * Cheap pre-check so plain items are never serialized: legacy items are tools or books without
     * current item data whose lore names one of the enchants.
     */
    private boolean mayBeLegacy(@Nullable ItemStack item) {
        if (item == null || !item.hasItemMeta()
                || (item.getType() != Material.ENCHANTED_BOOK && ToolType.fromMaterial(item.getType()) == null)) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();
        if (!meta.hasLore()
                || meta.getPersistentDataContainer().has(UltimateToolsApi.getENCHANTS_KEY(), PersistentDataType.STRING)) {
            return false;
        }

        // Fully qualified: the simple name collides with VInject's @Component.
        for (net.kyori.adventure.text.Component line : meta.lore()) {
            String text = PlainTextComponentSerializer.plainText().serialize(line).trim();
            for (ToolEnchant enchant : this.enchantManager.getEnchants()) {
                if (text.equalsIgnoreCase(enchant.getDisplayName())) {
                    return true;
                }
            }
        }
        return false;
    }
}
