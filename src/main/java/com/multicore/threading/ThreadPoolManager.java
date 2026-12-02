package com.multicore.threading;

import com.multicore.MultiCoreMod;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Manages thread pools for parallelizing Minecraft operations.
 * Distributes work across all available CPU cores.
 */
public class ThreadPoolManager {
    private static ExecutorService serverTickPool;
    private static ExecutorService chunkGenPool;
    private static ExecutorService entityTickPool;
    private static ExecutorService pathfindingPool;
    private static ExecutorService lightingPool;
    private static ExecutorService generalPool;
    
    private static int totalCores;
    private static boolean initialized = false;

    /**
     * Initialize all thread pools based on available CPU cores.
     */
    public static void initialize(int cores) {
        if (initialized) return;
        
        totalCores = cores;
        MultiCoreMod.LOGGER.info("Initializing thread pools with {} total cores", cores);
        
        // Allocate cores to different pools based on workload characteristics
        // Server tick: handles main game logic distribution
        int serverTickThreads = Math.max(2, cores / 4);
        serverTickPool = createPool("MultiCore-ServerTick", serverTickThreads);
        
        // Chunk generation: CPU intensive, benefits from more threads
        int chunkGenThreads = Math.max(2, cores / 3);
        chunkGenPool = createPool("MultiCore-ChunkGen", chunkGenThreads);
        
        // Entity ticking: moderate parallelism
        int entityTickThreads = Math.max(2, cores / 4);
        entityTickPool = createPool("MultiCore-EntityTick", entityTickThreads);
        
        // Pathfinding: can be highly parallelized
        int pathfindingThreads = Math.max(2, cores / 6);
        pathfindingPool = createPool("MultiCore-Pathfinding", pathfindingThreads);
        
        // Lighting calculations: benefits from parallelism
        int lightingThreads = Math.max(2, cores / 6);
        lightingPool = createPool("MultiCore-Lighting", lightingThreads);
        
        // General purpose pool for remaining work
        int generalThreads = Math.max(2, cores / 4);
        generalPool = createPool("MultiCore-General", generalThreads);
        
        initialized = true;
        
        int totalThreads = serverTickThreads + chunkGenThreads + entityTickThreads + 
                          pathfindingThreads + lightingThreads + generalThreads;
        MultiCoreMod.LOGGER.info("Thread pools initialized with {} total worker threads across 6 pools", totalThreads);
    }

    private static ExecutorService createPool(String name, int threads) {
        AtomicInteger counter = new AtomicInteger(0);
        return Executors.newFixedThreadPool(threads, r -> {
            Thread t = new Thread(r);
            t.setName(name + "-" + counter.getAndIncrement());
            t.setDaemon(true);
            t.setPriority(Thread.NORM_PRIORITY);
            return t;
        });
    }

    public static ExecutorService getServerTickPool() {
        return serverTickPool;
    }

    public static ExecutorService getChunkGenPool() {
        return chunkGenPool;
    }

    public static ExecutorService getEntityTickPool() {
        return entityTickPool;
    }

    public static ExecutorService getPathfindingPool() {
        return pathfindingPool;
    }

    public static ExecutorService getLightingPool() {
        return lightingPool;
    }

    public static ExecutorService getGeneralPool() {
        return generalPool;
    }

    public static int getTotalCores() {
        return totalCores;
    }

    /**
     * Submit a task and wait for its result (blocking).
     */
    public static <T> T submitAndWait(ExecutorService pool, Callable<T> task) throws Exception {
        Future<T> future = pool.submit(task);
        return future.get();
    }

    /**
     * Submit a task without waiting for result (fire-and-forget).
     */
    public static Future<?> submitAsync(ExecutorService pool, Runnable task) {
        return pool.submit(task);
    }

    /**
     * Execute a batch of tasks in parallel and wait for all to complete.
     */
    public static void executeBatch(ExecutorService pool, Runnable[] tasks) throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(tasks.length);
        for (Runnable task : tasks) {
            pool.submit(() -> {
                try {
                    task.run();
                } finally {
                    latch.countDown();
                }
            });
        }
        latch.await();
    }

    /**
     * Shutdown all thread pools gracefully.
     */
    public static void shutdown() {
        if (!initialized) return;
        
        MultiCoreMod.LOGGER.info("Shutting down MultiCore thread pools...");
        
        shutdownPool(serverTickPool, "ServerTick");
        shutdownPool(chunkGenPool, "ChunkGen");
        shutdownPool(entityTickPool, "EntityTick");
        shutdownPool(pathfindingPool, "Pathfinding");
        shutdownPool(lightingPool, "Lighting");
        shutdownPool(generalPool, "General");
        
        initialized = false;
    }

    private static void shutdownPool(ExecutorService pool, String name) {
        if (pool != null) {
            pool.shutdown();
            try {
                if (!pool.awaitTermination(5, TimeUnit.SECONDS)) {
                    pool.shutdownNow();
                    MultiCoreMod.LOGGER.warn("Pool {} did not terminate gracefully, forced shutdown", name);
                }
            } catch (InterruptedException e) {
                pool.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }
}
