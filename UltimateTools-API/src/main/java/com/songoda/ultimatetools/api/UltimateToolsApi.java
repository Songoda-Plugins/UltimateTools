package com.songoda.ultimatetools.api;

import com.songoda.core.vinject.annotation.Api;
import com.songoda.ultimatetools.api.manager.EnchantManager;
import lombok.Getter;
import net.vortexdevelopment.vinject.annotation.Inject;
import org.bukkit.NamespacedKey;

/**
 * The main API entrypoint for UltimateTools.
 * Provides static access to all plugin services and managers.
 */
@Api
public final class UltimateToolsApi {

    /**
     * Item data key holding the ids of the tool enchants on an item, joined by {@code ;}.
     */
    @Getter
    private static final NamespacedKey ENCHANTS_KEY = new NamespacedKey("ultimatetools", "enchants");

    /**
     * Item data key holding the chest a Remote Loot tool is linked to, as {@code world:x:y:z}.
     */
    @Getter
    private static final NamespacedKey REMOTE_LOOT_KEY = new NamespacedKey("ultimatetools", "remote_loot");

    @Inject @Getter private static EnchantManager enchantManager;

    private UltimateToolsApi() {
    }
}
