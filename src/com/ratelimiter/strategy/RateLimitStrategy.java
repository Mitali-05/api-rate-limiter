package com.ratelimiter.strategy;

/**
 * Strategy interface — separates WHAT algorithm is used from HOW
 * the rate limiter or proxy uses it.
 *
 * Any new algorithm (token bucket, leaky bucket, etc.) just needs
 * to implement this single method.
 *
 * DESIGN PATTERN: Strategy
 * WHY: An if/else chain of algorithm choices violates the Open/Closed Principle.
 *      Adding a new algorithm here requires only a new class — zero edits to
 *      existing code.
 */
public interface RateLimitStrategy {

    /**
     * Checks (and records) whether the given user is within their rate limit.
     *
     * @param userId the stable identifier of the requesting user
     * @return true if the request should be allowed; false if it should be denied
     */
    boolean isAllowed(String userId);

    /**
     * Descriptive name used for logging and diagnostics.
     */
    String getAlgorithmName();
}
