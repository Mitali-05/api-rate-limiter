package com.ratelimiter.strategy;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sliding Window Log Rate Limiting
 * ──────────────────────────────────
 * LOGIC:
 *   1. For each user, maintain a queue of timestamps of past requests.
 *   2. On each new request:
 *      a. Remove all timestamps older than (now - windowSizeMs).
 *         This "slides" the window forward to the present moment.
 *      b. Count remaining timestamps in the queue (= requests in the live window).
 *      c. If count < maxRequests → record the timestamp, allow.
 *      d. If count >= maxRequests → deny.
 *
 * WHY IT'S BETTER THAN FIXED WINDOW:
 *   There is no boundary burst. At any moment in time, looking back exactly
 *   `windowSizeMs`, the user can have sent at most `maxRequests`.
 *
 * TRADE-OFF:
 *   Higher memory usage: O(maxRequests) timestamps per user vs O(1) for
 *   Fixed Window. For very high-traffic APIs, consider Sliding Window Counter
 *   or Token Bucket instead.
 *
 * THREAD SAFETY:
 *   isAllowed is synchronized to prevent concurrent timestamp log corruption.
 *   For higher throughput, replace with per-user ReentrantLock (striped locking).
 */
public class SlidingWindowStrategy implements RateLimitStrategy {

    private final int  maxRequests;
    private final long windowSizeMs;

    // userId → sorted queue of request timestamps (oldest first)
    private final ConcurrentHashMap<String, Deque<Long>> requestLogs
        = new ConcurrentHashMap<>();

    public SlidingWindowStrategy(int maxRequests, long windowSizeMs) {
        if (maxRequests  <= 0) throw new IllegalArgumentException("maxRequests must be > 0");
        if (windowSizeMs <= 0) throw new IllegalArgumentException("windowSizeMs must be > 0");
        this.maxRequests  = maxRequests;
        this.windowSizeMs = windowSizeMs;
    }

    @Override
    public synchronized boolean isAllowed(String userId) {
        long        now    = System.currentTimeMillis();
        long        cutoff = now - windowSizeMs;
        Deque<Long> log    = requestLogs.computeIfAbsent(userId, k -> new ArrayDeque<>());

        // Evict timestamps outside the current window (slide the window forward)
        while (!log.isEmpty() && log.peekFirst() <= cutoff) {
            log.pollFirst();
        }

        if (log.size() < maxRequests) {
            log.addLast(now);   // record this request timestamp
            return true;
        }
        return false;
    }

    @Override
    public String getAlgorithmName() {
        return String.format("SlidingWindow(max=%d, window=%dms)", maxRequests, windowSizeMs);
    }
}
