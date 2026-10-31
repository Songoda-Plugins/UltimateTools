package com.songoda.ultimatetools.api.event;

import com.songoda.ultimatetools.api.enchant.ToolEnchant;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * Called before a player applies a tool enchant book to a tool.
 * Cancelling this event leaves both the tool and the book untouched.
 */
public class ToolEnchantApplyEvent extends PlayerEvent implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();

    private final ItemStack tool;
    private final ToolEnchant enchant;
    private boolean cancelled = false;

    public ToolEnchantApplyEvent(@NotNull Player who, @NotNull ItemStack tool, @NotNull ToolEnchant enchant) {
        super(who);
        this.tool = tool;
        this.enchant = enchant;
    }

    public static @NotNull HandlerList getHandlerList() {
        return HANDLERS;
    }

    /**
     * Gets the tool the enchant is being applied to.
     *
     * @return The tool item
     */
    public @NotNull ItemStack getTool() {
        return this.tool;
    }

    /**
     * Gets the enchant being applied.
     *
     * @return The enchant
     */
    public @NotNull ToolEnchant getEnchant() {
        return this.enchant;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }
}
