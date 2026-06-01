package com.ratelimiter.strategy;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Fixed Window Rate Limiting
 * ───────────────────────────
 * LOGIC:
 *   1. Divide time into fixed buckets of `windowSizeMs` milliseconds.
 *   2. Each bucket tracks how many requests a user has made.
 *   3. If count < maxRequests → allow and increment.
 *   4. If count >= maxRequests → deny.
 *   5. When the current time moves into a new bucket, reset the counter.
 *
 * TRADE-OFF:
 *   Simple and memory-efficient O(1) per user. However, a user can send
 *   maxRequests at the very end of window N and maxRequests again at the
 *   start of window N+1, effectively doubling the rate across a window
 *   boundary ("boundary burst problem").
 *
 * THREAD SAFETY:
 *   ConcurrentHashMap for lock-free reads. The isAllowed method is
 *   synchronized to prevent race conditions on count + window reset.
 */
public class FixedWindowStrategy implements RateLimitStrategy {

    private final int  maxRequests;
    private final long windowSizeMs;

    // userId → request count in the current window
    private final ConcurrentHashMap<String, AtomicInteger> requestCounts
        = new ConcurrentHashMap<>();

    // userId → epoch-ms timestamp when the current window started
    private final ConcurrentHashMap<String, Long> windowStartTimes
        = new ConcurrentHashMap<>();

    public FixedWindowStrategy(int maxRequests, long windowSizeMs) {
        if (maxRequests  <= 0) throw new IllegalArgumentException("maxRequests must be > 0");
        if (windowSizeMs <= 0) throw new IllegalArgumentException("windowSizeMs must be > 0");
        this.maxRequests  = maxRequests;
        this.windowSizeMs = windowSizeMs;
    }

    @Override
    public synchronized boolean isAllowed(String userId) {
        long now         = System.currentTimeMillis();
        long windowStart = windowStartTimes.getOrDefault(userId, now);

        // Cross into a new window → reset state for this user
        if (now - windowStart >= windowSizeMs) {
            windowStartTimes.put(userId, now);
            requestCounts.put(userId, new AtomicInteger(0));
        }

        AtomicInteger count = requestCounts.computeIfAbsent(
            userId, k -> new AtomicInteger(0)
        );

        if (count.get() < maxRequests) {
            count.incrementAndGet();
            return true;
        }
        return false;
    }

    @Override
    public String getAlgorithmName() {
        return String.format("FixedWindow(max=%d, window=%dms)", maxRequests, windowSizeMs);
    }
}
