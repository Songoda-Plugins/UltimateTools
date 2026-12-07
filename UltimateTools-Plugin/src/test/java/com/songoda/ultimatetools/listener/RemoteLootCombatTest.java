package com.songoda.ultimatetools.listener;

import com.songoda.ultimatetools.utils.ChestLink;
import org.bukkit.NamespacedKey;
import org.bukkit.persistence.PersistentDataContainer;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class RemoteLootCombatTest {

    private static final UUID FIRST_PLAYER = UUID.fromString("930490e1-db5e-4128-83a8-30488088b81c");
    private static final UUID SECOND_PLAYER = UUID.fromString("e9ab0540-f279-4a56-a4af-7dab20d23989");
    private static final ChestLink FIRST_CHEST = new ChestLink("world", 10, 64, 20);
    private static final ChestLink SECOND_CHEST = new ChestLink("world_nether", -20, 70, 50);

    private final Map<NamespacedKey, Object> values = new HashMap<>();
    private final PersistentDataContainer data = PersistentDataContainer.class.cast(Proxy.newProxyInstance(
            PersistentDataContainer.class.getClassLoader(), new Class<?>[]{PersistentDataContainer.class},
            (proxy, method, args) -> switch (method.getName()) {
                case "set" -> this.values.put((NamespacedKey) args[0], args[2]);
                case "get" -> this.values.get(args[0]);
                case "remove" -> this.values.remove(args[0]);
                default -> throw new AssertionError("Unexpected mob data access: " + method.getName());
            }));

    @Test
    void consumesTheAttackTimeChestLinkOnlyOnce() {
        RemoteLootListener.storeMobLink(this.data, FIRST_PLAYER, FIRST_CHEST);

        assertEquals(FIRST_CHEST, RemoteLootListener.takeMobLink(this.data, FIRST_PLAYER));
        assertNull(RemoteLootListener.takeMobLink(this.data, FIRST_PLAYER));
    }

    @Test
    void aDifferentCreditedKillerDoesNotInheritTheLink() {
        RemoteLootListener.storeMobLink(this.data, FIRST_PLAYER, FIRST_CHEST);

        assertNull(RemoteLootListener.takeMobLink(this.data, SECOND_PLAYER));
        assertNull(RemoteLootListener.takeMobLink(this.data, FIRST_PLAYER));
    }

    @Test
    void aNewLinkedAttackerReplacesThePreviousAttack() {
        RemoteLootListener.storeMobLink(this.data, FIRST_PLAYER, FIRST_CHEST);
        RemoteLootListener.storeMobLink(this.data, SECOND_PLAYER, SECOND_CHEST);

        assertEquals(SECOND_CHEST, RemoteLootListener.takeMobLink(this.data, SECOND_PLAYER));
    }

    @Test
    void laterUnlinkedMeleeAndProjectileDamageClearTheOldLink() {
        RemoteLootListener.storeMobLink(this.data, FIRST_PLAYER, FIRST_CHEST);
        RemoteLootListener.storeMobLink(this.data, FIRST_PLAYER, null);
        assertNull(RemoteLootListener.takeMobLink(this.data, FIRST_PLAYER));

        RemoteLootListener.storeMobLink(this.data, FIRST_PLAYER, FIRST_CHEST);
        RemoteLootListener.storeMobLink(this.data, null, null);
        assertNull(RemoteLootListener.takeMobLink(this.data, FIRST_PLAYER));
    }
}
