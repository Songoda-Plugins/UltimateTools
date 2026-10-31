package com.songoda.ultimatetools.manager;

import com.songoda.core.text.MiniMessagePlaceholder;
import com.songoda.core.text.lang.Lang;
import com.songoda.ultimatetools.api.UltimateToolsApi;
import com.songoda.ultimatetools.api.enchant.ToolEnchant;
import com.songoda.ultimatetools.api.manager.EnchantManager;
import com.songoda.ultimatetools.enchant.BuiltInEnchant;
import com.songoda.ultimatetools.enchant.EnchantIds;
import com.songoda.ultimatetools.utils.ToolGlow;
import net.vortexdevelopment.vinject.annotation.component.Component;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Service holding the enchant registry and reading and writing enchants on items.
 */
@Component
public class EnchantManagerImpl implements EnchantManager {

    private final Map<String, ToolEnchant> enchantsById = new ConcurrentHashMap<>();
    private final List<ToolEnchant> enchants = new CopyOnWriteArrayList<>();

    public EnchantManagerImpl() {
        for (BuiltInEnchant enchant : BuiltInEnchant.values()) {
            registerEnchant(enchant);
        }
    }

    @Override
    public boolean registerEnchant(@NotNull ToolEnchant enchant) {
        if (this.enchantsById.putIfAbsent(EnchantIds.normalize(enchant.getId()), enchant) != null) {
            return false;
        }

        this.enchants.add(enchant);
        return true;
    }

    @Override
    public @Nullable ToolEnchant getEnchant(@NotNull String id) {
        return this.enchantsById.get(EnchantIds.normalize(id));
    }

    @Override
    public @NotNull Collection<ToolEnchant> getEnchants() {
        return Collections.unmodifiableList(this.enchants);
    }

    @Override
    public @NotNull List<ToolEnchant> getEnchants(@Nullable ItemStack item) {
        List<String> ids = readIds(item);
        if (ids.isEmpty()) {
            return Collections.emptyList();
        }

        List<ToolEnchant> found = new ArrayList<>(ids.size());
        for (String id : ids) {
            ToolEnchant enchant = this.enchantsById.get(id);
            if (enchant != null) {
                found.add(enchant);
            }
        }
        return found;
    }

    @Override
    public boolean isEnchanted(@Nullable ItemStack item) {
        return !readIds(item).isEmpty();
    }

    @Override
    public boolean hasEnchant(@Nullable ItemStack item, @NotNull ToolEnchant enchant) {
        return readIds(item).contains(EnchantIds.normalize(enchant.getId()));
    }

    @Override
    public boolean applyEnchant(@NotNull ItemStack item, @NotNull ToolEnchant enchant) {
        if (!enchant.isApplicable(item.getType())) {
            return false;
        }

        return writeEnchant(item, enchant);
    }

    @Override
    public @NotNull ItemStack createBook(@NotNull ToolEnchant enchant) {
        ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = book.getItemMeta();
        meta.displayName(Lang.getComponent("Item.Book Name"));
        book.setItemMeta(meta);

        writeEnchant(book, enchant);
        return book;
    }

    private boolean writeEnchant(ItemStack item, ToolEnchant enchant) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }

        String id = EnchantIds.normalize(enchant.getId());
        List<String> ids = EnchantIds.decode(
                meta.getPersistentDataContainer().get(UltimateToolsApi.getENCHANTS_KEY(), PersistentDataType.STRING));
        if (ids.contains(id)) {
            return false;
        }

        ids.add(id);
        meta.getPersistentDataContainer().set(
                UltimateToolsApi.getENCHANTS_KEY(), PersistentDataType.STRING, EnchantIds.encode(ids));

        // Fully qualified: the simple name collides with VInject's @Component.
        List<net.kyori.adventure.text.Component> lore = meta.hasLore() ? new ArrayList<>(meta.lore()) : new ArrayList<>();
        lore.add(Lang.getComponent("Item.Enchant Lore", new MiniMessagePlaceholder("enchant", enchant.getDisplayName())));
        meta.lore(lore);

        // Enchanted books already glow on their own.
        if (item.getType() != Material.ENCHANTED_BOOK) {
            ToolGlow.apply(meta);
        }

        item.setItemMeta(meta);
        return true;
    }

    private List<String> readIds(@Nullable ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) {
            return Collections.emptyList();
        }

        return EnchantIds.decode(item.getItemMeta().getPersistentDataContainer()
                .get(UltimateToolsApi.getENCHANTS_KEY(), PersistentDataType.STRING));
    }
}
