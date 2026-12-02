package com.multicore.threading;

import com.multicore.MultiCoreMod;
import java.util.concurrent.atomic.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.*;

/**
 * Tracks performance metrics for parallel operations.
 * Provides insight into how well the mod is utilizing CPU cores.
 */
public class PerformanceMonitor {
    private static final AtomicLong totalTasksExecuted = new AtomicLong(0);
    private static final AtomicLong totalTasksQueued = new AtomicLong(0);
    private static final AtomicLong totalTimeSaved = new AtomicLong(0); // nanoseconds
    private static final Map<String, AtomicLong> poolTaskCounts = new ConcurrentHashMap<>();
    private static final Map<String, AtomicLong> poolTimes = new ConcurrentHashMap<>();
    
    /**
     * Record a task execution.
     */
    public static void recordTask(String poolName, long executionTimeNanos) {
        totalTasksExecuted.incrementAndGet();
        poolTaskCounts.computeIfAbsent(poolName, k -> new AtomicLong(0)).incrementAndGet();
        poolTimes.computeIfAbsent(poolName, k -> new AtomicLong(0)).addAndGet(executionTimeNanos);
    }

    /**
     * Record a task being queued.
     */
    public static void recordQueued(String poolName) {
        totalTasksQueued.incrementAndGet();
    }

    /**
     * Record estimated time saved by parallelization.
     */
    public static void recordTimeSaved(long nanoseconds) {
        totalTimeSaved.addAndGet(nanoseconds);
    }

    /**
     * Get a formatted performance report.
     */
    public static String getReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== MultiCore Performance Report ===\n");
        sb.append(String.format("Total tasks executed: %,d\n", totalTasksExecuted.get()));
        sb.append(String.format("Total tasks queued: %,d\n", totalTasksQueued.get()));
        sb.append(String.format("Estimated time saved: %.2f seconds\n", totalTimeSaved.get() / 1_000_000_000.0));
        sb.append("\nPer-pool statistics:\n");
        
        for (Map.Entry<String, AtomicLong> entry : poolTaskCounts.entrySet()) {
            String pool = entry.getKey();
            long tasks = entry.getValue().get();
            long time = poolTimes.getOrDefault(pool, new AtomicLong(0)).get();
            sb.append(String.format("  %-15s: %,d tasks, %.2fs total\n", 
                pool, tasks, time / 1_000_000_000.0));
        }
        
        sb.append("=====================================");
        return sb.toString();
    }

    /**
     * Log the current performance report.
     */
    public static void logReport() {
        MultiCoreMod.LOGGER.info("\n{}", getReport());
    }

    /**
     * Reset all counters.
     */
    public static void reset() {
        totalTasksExecuted.set(0);
        totalTasksQueued.set(0);
        totalTimeSaved.set(0);
        poolTaskCounts.clear();
        poolTimes.clear();
    }
}
