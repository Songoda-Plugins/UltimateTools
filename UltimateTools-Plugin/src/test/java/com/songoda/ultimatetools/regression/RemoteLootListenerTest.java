package com.songoda.ultimatetools.regression;

import com.songoda.ultimatetools.api.manager.EnchantManager;
import com.songoda.ultimatetools.listener.RemoteLootListener;
import com.songoda.ultimatetools.manager.RemoteLootManager;
import com.songoda.ultimatetools.utils.ChestLink;
import net.vortexdevelopment.vinject.annotation.component.Root;
import net.vortexdevelopment.vinject.di.DependencyContainer;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RemoteLootListenerTest {

    private RecordingRemoteLootManager manager;
    private RemoteLootListener listener;

    @BeforeEach
    void setUp() {
        DependencyContainer container = new DependencyContainer(TestRoot.class.getAnnotation(Root.class), TestRoot.class, null, null, null, null);
        this.manager = container.newInstance(RecordingRemoteLootManager.class);
        container.getDependencies().put(EnchantManager.class, proxy(EnchantManager.class, (object, method, args) -> {
            throw new AssertionError("Drop routing must not calculate or apply enchants");
        }));
        this.listener = container.newInstance(RemoteLootListener.class);
    }

    @Test
    void forwardsActualCustomDropsWithoutRecalculatingVanillaLoot() {
        ItemStack customDrop = new TestItemStack(Material.EMERALD, 7);
        BlockDropItemEvent event = event(customDrop);

        this.listener.onBlockDrop(event);

        assertTrue(event.getItems().isEmpty());
        assertEquals(1, this.manager.deliveries);
        assertEquals(1, this.manager.delivered.size());
        ItemStack delivered = this.manager.delivered.get(0);
        assertEquals(Material.EMERALD, delivered.getType());
        assertEquals(7, delivered.getAmount());
        assertNotSame(customDrop, delivered);
        assertEquals(7, customDrop.getAmount());
    }

    @Test
    void leavesSuppressedDropsEmptyWithoutCreatingLoot() {
        BlockDropItemEvent event = event();

        this.listener.onBlockDrop(event);

        assertTrue(event.getItems().isEmpty());
        assertEquals(0, this.manager.deliveries);
    }

    @Test
    void leavesActualDropsUntouchedWhenToolHasNoActiveLink() {
        this.manager.activeLink = null;
        BlockDropItemEvent event = event(new TestItemStack(Material.EMERALD, 7));
        Item originalDrop = event.getItems().get(0);

        this.listener.onBlockDrop(event);

        assertEquals(1, event.getItems().size());
        assertSame(originalDrop, event.getItems().get(0));
        assertEquals(0, this.manager.deliveries);
    }

    @Test
    void leavesActualDropsUntouchedForNonRoutableBlock() {
        this.manager.routable = false;
        BlockDropItemEvent event = event(new TestItemStack(Material.EMERALD, 7));
        Item originalDrop = event.getItems().get(0);

        this.listener.onBlockDrop(event);

        assertEquals(1, event.getItems().size());
        assertSame(originalDrop, event.getItems().get(0));
        assertEquals(0, this.manager.deliveries);
    }

    private static BlockDropItemEvent event(ItemStack... drops) {
        Block block = proxy(Block.class, (object, method, args) -> {
            if (method.getName().equals("getLocation")) {
                return new Location(null, 12, 64, 20);
            }
            throw new AssertionError("Unexpected block access: " + method.getName());
        });
        BlockState state = proxy(BlockState.class, (object, method, args) -> {
            if (method.getName().equals("getType")) {
                return Material.STONE;
            }
            throw new AssertionError("Unexpected block state access: " + method.getName());
        });
        PlayerInventory inventory = proxy(PlayerInventory.class, (object, method, args) -> {
            if (method.getName().equals("getItemInMainHand")) {
                return new TestItemStack(Material.DIAMOND_PICKAXE, 1);
            }
            throw new AssertionError("Unexpected inventory access: " + method.getName());
        });
        Player player = proxy(Player.class, (object, method, args) -> switch (method.getName()) {
            case "getGameMode" -> GameMode.SURVIVAL;
            case "getInventory" -> inventory;
            default -> throw new AssertionError("Unexpected player access: " + method.getName());
        });
        List<Item> entities = new ArrayList<>();
        for (ItemStack drop : drops) {
            entities.add(proxy(Item.class, (object, method, args) -> {
                if (method.getName().equals("getItemStack")) {
                    return drop;
                }
                throw new AssertionError("Unexpected item access: " + method.getName());
            }));
        }
        return new BlockDropItemEvent(block, state, player, entities);
    }

    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler));
    }

    @Root(packageName = "com.songoda.ultimatetools.regression.empty", loadProperties = false)
    private static final class TestRoot {
    }

    private static final class RecordingRemoteLootManager extends RemoteLootManager {
        private ChestLink activeLink = new ChestLink("world", 10, 64, -5);
        private boolean routable = true;
        private int deliveries;
        private List<ItemStack> delivered = List.of();

        @Override
        public ChestLink getActiveLink(ItemStack tool) {
            return this.activeLink;
        }

        @Override
        public boolean isRoutable(Material block) {
            assertEquals(Material.STONE, block);
            return this.routable;
        }

        @Override
        public void deliver(ChestLink link, Collection<ItemStack> drops, Location fallback) {
            assertSame(this.activeLink, link);
            this.deliveries++;
            this.delivered = new ArrayList<>(drops);
        }
    }

    private static final class TestItemStack extends ItemStack {
        private final Material material;
        private final int count;

        private TestItemStack(Material material, int count) {
            this.material = material;
            this.count = count;
        }

        @Override
        public Material getType() {
            return this.material;
        }

        @Override
        public int getAmount() {
            return this.count;
        }

        @Override
        public ItemStack clone() {
            return new TestItemStack(this.material, this.count);
        }
    }
}
