package com.multicore.threading;

import com.multicore.MultiCoreMod;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;

/**
 * Core parallelization engine that distributes work across CPU cores.
 * Provides utilities for splitting workloads and executing them in parallel.
 */
public class ParallelExecutor {
    
    /**
     * Execute a task for each element in a collection in parallel.
     * Work is automatically distributed across available cores.
     * 
     * @param items The collection of items to process
     * @param action The action to perform on each item
     * @param pool The thread pool to use
     */
    public static <T> void forEachParallel(Collection<T> items, Consumer<T> action, ExecutorService pool) 
            throws InterruptedException {
        if (items.isEmpty()) return;
        
        int size = items.size();
        int cores = ThreadPoolManager.getTotalCores();
        
        // For small collections, just process sequentially to avoid overhead
        if (size < cores) {
            items.forEach(action);
            return;
        }
        
        // Split work into chunks and distribute across threads
        CountDownLatch latch = new CountDownLatch(items.size());
        
        for (T item : items) {
            pool.submit(() -> {
                try {
                    action.accept(item);
                } catch (Exception e) {
                    MultiCoreMod.LOGGER.error("Error in parallel task", e);
                } finally {
                    latch.countDown();
                }
            });
        }
        
        latch.await();
    }

    /**
     * Split a list into approximately equal-sized chunks for parallel processing.
     * 
     * @param list The list to split
     * @param numChunks Number of chunks to create (usually = number of cores)
     * @return List of sublists
     */
    public static <T> List<List<T>> splitIntoChunks(List<T> list, int numChunks) {
        List<List<T>> chunks = new ArrayList<>(numChunks);
        if (list.isEmpty()) return chunks;
        
        int chunkSize = Math.max(1, (int) Math.ceil((double) list.size() / numChunks));
        
        for (int i = 0; i < list.size(); i += chunkSize) {
            chunks.add(list.subList(i, Math.min(i + chunkSize, list.size())));
        }
        
        return chunks;
    }

    /**
     * Execute tasks in parallel with a result collection.
     * 
     * @param tasks List of callable tasks
     * @param pool Thread pool to use
     * @return List of results
     */
    public static <T> List<T> invokeAllParallel(List<Callable<T>> tasks, ExecutorService pool) 
            throws InterruptedException, ExecutionException {
        List<Future<T>> futures = pool.invokeAll(tasks);
        List<T> results = new ArrayList<>(futures.size());
        
        for (Future<T> future : futures) {
            results.add(future.get());
        }
        
        return results;
    }

    /**
     * Partition work across cores using a work-stealing approach.
     * Each core picks up new work as it finishes its current task.
     * 
     * @param workItems Items to process
     * @param processor Function to process each item
     * @param pool Thread pool
     */
    public static <T> void workStealing(List<T> workItems, Consumer<T> processor, ExecutorService pool) 
            throws InterruptedException {
        if (workItems.isEmpty()) return;
        
        ConcurrentLinkedQueue<T> workQueue = new ConcurrentLinkedQueue<>(workItems);
        CountDownLatch latch = new CountDownLatch(ThreadPoolManager.getTotalCores());
        
        for (int i = 0; i < ThreadPoolManager.getTotalCores(); i++) {
            pool.submit(() -> {
                try {
                    T item;
                    while ((item = workQueue.poll()) != null) {
                        try {
                            processor.accept(item);
                        } catch (Exception e) {
                            MultiCoreMod.LOGGER.error("Error in work-stealing task", e);
                        }
                    }
                } finally {
                    latch.countDown();
                }
            });
        }
        
        latch.await();
    }

    /**
     * Execute a map-reduce operation in parallel.
     * 
     * @param items Input items
     * @param mapper Function to map each item
     * @param reducer Function to combine results
     * @param identity Identity value for reduction
     * @param pool Thread pool
     * @return Reduced result
     */
    public static <T, R> R mapReduce(List<T> items, 
                                      java.util.function.Function<T, R> mapper,
                                      java.util.function.BinaryOperator<R> reducer,
                                      R identity,
                                      ExecutorService pool) throws InterruptedException, ExecutionException {
        int cores = ThreadPoolManager.getTotalCores();
        List<List<T>> chunks = splitIntoChunks(items, cores);
        
        List<Callable<R>> tasks = new ArrayList<>();
        for (List<T> chunk : chunks) {
            tasks.add(() -> {
                R result = identity;
                for (T item : chunk) {
                    result = reducer.apply(result, mapper.apply(item));
                }
                return result;
            });
        }
        
        List<R> partialResults = invokeAllParallel(tasks, pool);
        
        R finalResult = identity;
        for (R partial : partialResults) {
            finalResult = reducer.apply(finalResult, partial);
        }
        
        return finalResult;
    }
}
