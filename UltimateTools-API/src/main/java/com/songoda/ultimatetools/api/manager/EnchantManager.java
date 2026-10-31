package com.songoda.ultimatetools.api.manager;

import com.songoda.ultimatetools.api.enchant.ToolEnchant;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;

/**
 * Service managing registered tool enchants and the enchants stored on items.
 */
public interface EnchantManager {

    /**
     * Registers a tool enchant so it can be given, applied and looked up.
     *
     * @param enchant The enchant to register
     * @return True if registered, false if the id is already taken
     */
    boolean registerEnchant(@NotNull ToolEnchant enchant);

    /**
     * Gets a registered enchant by id. Lookup ignores case and treats spaces as underscores.
     *
     * @param id The enchant id
     * @return The enchant, or null if none is registered under that id
     */
    @Nullable ToolEnchant getEnchant(@NotNull String id);

    /**
     * Gets all registered enchants in registration order.
     *
     * @return The registered enchants
     */
    @NotNull Collection<ToolEnchant> getEnchants();

    /**
     * Gets the registered enchants present on an item.
     *
     * @param item The item to read
     * @return The enchants on the item, empty if there are none
     */
    @NotNull List<ToolEnchant> getEnchants(@Nullable ItemStack item);

    /**
     * Checks if an item carries at least one tool enchant.
     *
     * @param item The item to test
     * @return True if the item is enchanted
     */
    boolean isEnchanted(@Nullable ItemStack item);

    /**
     * Checks if an item carries a specific tool enchant.
     *
     * @param item    The item to test
     * @param enchant The enchant to look for
     * @return True if the item has the enchant
     */
    boolean hasEnchant(@Nullable ItemStack item, @NotNull ToolEnchant enchant);

    /**
     * Adds a tool enchant to an item.
     *
     * @param item    The item to modify
     * @param enchant The enchant to add
     * @return True if added, false if the item already has it or is not an applicable tool
     */
    boolean applyEnchant(@NotNull ItemStack item, @NotNull ToolEnchant enchant);

    /**
     * Creates the enchanted book players use to apply an enchant.
     *
     * @param enchant The enchant the book carries
     * @return The book item
     */
    @NotNull ItemStack createBook(@NotNull ToolEnchant enchant);
}
