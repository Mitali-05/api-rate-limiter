package com.ratelimiter.service;

import com.ratelimiter.model.ApiRequest;
import com.ratelimiter.model.RateLimitResult;
import com.ratelimiter.strategy.RateLimitStrategy;

import java.util.logging.Logger;

/**
 * DESIGN PATTERN: Singleton
 * ──────────────────────────
 * Central service that owns the rate-limiting orchestration logic.
 *
 * Uses double-checked locking for thread-safe lazy initialization:
 *   - Lazy: instance not created until first use (saves resources at startup).
 *   - Thread-safe: volatile + synchronized block prevents two threads from
 *     each creating an instance during the very first concurrent call.
 *
 * WHY SINGLETON HERE (not a static class)?
 *   1. Can implement interfaces — making it mockable and testable.
 *   2. Supports lazy initialization — static classes initialize at class load.
 *   3. A real object with a lifecycle — can be extended or proxied if needed.
 *   4. Centralized state: all proxies share ONE consistent view of request
 *      history. If each proxy had its own instance, limits would never fire.
 */
public final class RateLimiterService {

    private static final Logger log = Logger.getLogger(RateLimiterService.class.getName());

    // volatile ensures changes are immediately visible across all threads
    private static volatile RateLimiterService instance;

    // Private constructor prevents external instantiation
    private RateLimiterService() {
        log.info("RateLimiterService (singleton) initialized.");
    }

    /**
     * Thread-safe lazy singleton via double-checked locking.
     */
    public static RateLimiterService getInstance() {
        if (instance == null) {                          // First check (no lock)
            synchronized (RateLimiterService.class) {
                if (instance == null) {                  // Second check (with lock)
                    instance = new RateLimiterService();
                }
            }
        }
        return instance;
    }

    /**
     * Core check — delegates the allow/deny decision to the injected strategy.
     * This service is algorithm-agnostic: it orchestrates the call and wraps
     * the result with a structured response.
     *
     * @param request  the incoming API request
     * @param strategy the rate-limiting algorithm to apply (Strategy pattern)
     * @return RateLimitResult carrying the decision and a descriptive message
     */
    public RateLimitResult checkRequest(ApiRequest request, RateLimitStrategy strategy) {
        String userId   = request.getUser().getUserId();
        String endpoint = request.getEndpoint();

        boolean allowed = strategy.isAllowed(userId);

        if (allowed) {
            String msg = String.format(
                "HTTP 200 | user=%-12s | endpoint=%-18s | algo=%s",
                userId, endpoint, strategy.getAlgorithmName()
            );
            log.fine(msg);
            return RateLimitResult.allow(msg);
        } else {
            String msg = String.format(
                "HTTP 429 | user=%-12s | endpoint=%-18s | algo=%s | RATE LIMIT EXCEEDED",
                userId, endpoint, strategy.getAlgorithmName()
            );
            log.warning(msg);
            return RateLimitResult.deny(msg);
        }
    }
}
