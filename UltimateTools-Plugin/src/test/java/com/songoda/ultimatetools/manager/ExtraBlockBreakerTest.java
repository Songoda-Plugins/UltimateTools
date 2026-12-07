package com.songoda.ultimatetools.manager;

import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExtraBlockBreakerTest {

    @Test
    void attemptsOnlyEligibleExtraBlocksThroughTheNormalPlayerBreakPath() {
        List<Integer> attempts = new ArrayList<>();
        ItemStack tool = new FakePickaxe();
        PlayerInventory inventory = proxy(PlayerInventory.class, (entity, method, args) -> switch (method.getName()) {
            case "getHeldItemSlot" -> 0;
            case "getItemInMainHand" -> tool;
            default -> throw new AssertionError("Unexpected inventory method: " + method.getName());
        });
        Player player = proxy(Player.class, (entity, method, args) -> switch (method.getName()) {
            case "getInventory" -> inventory;
            case "getGameMode" -> GameMode.CREATIVE;
            case "breakBlock" -> {
                int x = ((Block) args[0]).getX();
                attempts.add(x);
                yield x != 15;
            }
            default -> throw new AssertionError("Unexpected player method: " + method.getName());
        });
        World world = proxy(World.class, (entity, method, args) -> switch (method.getName()) {
            case "getMinHeight" -> 64;
            case "getMaxHeight" -> 65;
            case "isChunkLoaded" -> (int) args[0] == 0 && (int) args[1] == 0;
            case "getBlockAt" -> block((World) entity, (int) args[0], (int) args[1], (int) args[2]);
            default -> throw new AssertionError("Unexpected world method: " + method.getName());
        });
        Block origin = block(world, 13, 64, 8);

        int broken = ExtraBlockBreaker.breakCubeBlocks(player, tool, origin, 14, 64, 8, 2,
                candidate -> candidate.getZ() == 8 && candidate.getX() >= 13);

        assertEquals(List.of(14, 15), attempts);
        assertEquals(1, broken);
    }

    private static Block block(World world, int x, int y, int z) {
        return proxy(Block.class, (entity, method, args) -> switch (method.getName()) {
            case "getWorld" -> world;
            case "getX" -> x;
            case "getY" -> y;
            case "getZ" -> z;
            default -> throw new AssertionError("Unexpected block method: " + method.getName());
        });
    }

    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler));
    }

    private static final class FakePickaxe extends ItemStack {
        @Override
        public Material getType() {
            return Material.DIAMOND_PICKAXE;
        }
    }
}
