package com.multicore.threading;

import com.multicore.MultiCoreMod;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/**
 * Thread-safe work queue that distributes tasks across cores
 * using a work-stealing algorithm for optimal load balancing.
 */
public class WorkStealingQueue<T> {
    private final ConcurrentLinkedDeque<T> deque = new ConcurrentLinkedDeque<>();
    private final AtomicInteger submittedCount = new AtomicInteger(0);
    private final AtomicInteger completedCount = new AtomicInteger(0);
    private final int maxSize;

    public WorkStealingQueue(int maxSize) {
        this.maxSize = maxSize;
    }

    /**
     * Add a work item to the queue.
     * @return true if added, false if queue is full
     */
    public boolean offer(T item) {
        if (deque.size() >= maxSize) {
            return false;
        }
        deque.addLast(item);
        submittedCount.incrementAndGet();
        return true;
    }

    /**
     * Take a work item from the queue (work-stealing: takes from opposite end).
     */
    public T poll() {
        T item = deque.pollFirst();
        if (item != null) {
            completedCount.incrementAndGet();
        }
        return item;
    }

    /**
     * Check if the queue is empty.
     */
    public boolean isEmpty() {
        return deque.isEmpty();
    }

    /**
     * Get current queue size.
     */
    public int size() {
        return deque.size();
    }

    /**
     * Get total submitted work items.
     */
    public int getSubmittedCount() {
        return submittedCount.get();
    }

    /**
     * Get total completed work items.
     */
    public int getCompletedCount() {
        return completedCount.get();
    }

    /**
     * Clear the queue.
     */
    public void clear() {
        deque.clear();
    }
}
