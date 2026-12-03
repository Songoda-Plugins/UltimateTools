package com.songoda.ultimatetools.manager;

import org.bukkit.Chunk;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RemoteLootManagerTest {

    @Test
    void failedLoadRoutesDropsToFallbackOnceWithoutSchedulingTheChest() {
        CompletableFuture<Chunk> chunkLoad = new CompletableFuture<>();
        List<String> routes = new ArrayList<>();
        CompletableFuture<Void> delivery = RemoteLootManager.afterChunkLoad(chunkLoad,
                () -> routes.add("chest"), () -> routes.add("fallback"));

        assertTrue(routes.isEmpty());
        chunkLoad.completeExceptionally(new IllegalStateException("Chunk load failed"));
        delivery.join();

        assertEquals(List.of("fallback"), routes);
    }

    @Test
    void cancelledLoadRoutesDropsToFallbackOnce() {
        CompletableFuture<Chunk> chunkLoad = new CompletableFuture<>();
        List<String> routes = new ArrayList<>();
        CompletableFuture<Void> delivery = RemoteLootManager.afterChunkLoad(chunkLoad,
                () -> routes.add("chest"), () -> routes.add("fallback"));

        chunkLoad.cancel(false);
        delivery.join();

        assertEquals(List.of("fallback"), routes);
    }

    @Test
    void missingChunkRoutesDropsToFallbackOnce() {
        List<String> routes = new ArrayList<>();
        RemoteLootManager.afterChunkLoad(CompletableFuture.completedFuture(null),
                () -> routes.add("chest"), () -> routes.add("fallback")).join();

        assertEquals(List.of("fallback"), routes);
    }

    @Test
    void loadedChunkRoutesDropsOnlyToTheChest() {
        List<String> routes = new ArrayList<>();
        RemoteLootManager.afterChunkLoad(CompletableFuture.completedFuture(loadedChunk()),
                () -> routes.add("chest"), () -> routes.add("fallback")).join();

        assertEquals(List.of("chest"), routes);
    }

    @Test
    void destinationFailureDoesNotReplayDropsThatMayAlreadyBeInTheChest() {
        List<String> routes = new ArrayList<>();
        IllegalStateException failure = new IllegalStateException("Chest delivery failed");
        CompletableFuture<Void> delivery = RemoteLootManager.afterChunkLoad(CompletableFuture.completedFuture(loadedChunk()), () -> {
            routes.add("chest");
            throw failure;
        }, () -> routes.add("fallback"));

        assertSame(failure, assertThrows(CompletionException.class, delivery::join).getCause());
        assertEquals(List.of("chest"), routes);
    }

    private static Chunk loadedChunk() {
        return Chunk.class.cast(Proxy.newProxyInstance(Chunk.class.getClassLoader(), new Class<?>[]{Chunk.class},
                (proxy, method, args) -> { throw new AssertionError("Unexpected chunk access: " + method.getName()); }));
    }
}
