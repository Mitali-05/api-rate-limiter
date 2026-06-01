package com.ratelimiter.model;

/**
 * Immutable value object returned by the rate limiter.
 * Carries the allow/deny decision and a human-readable message.
 */
public final class RateLimitResult {

    private final boolean allowed;
    private final String  message;

    private RateLimitResult(boolean allowed, String message) {
        this.allowed = allowed;
        this.message = message;
    }

    // ── Factory methods ──────────────────────────────────────────────────────

    public static RateLimitResult allow(String message) {
        return new RateLimitResult(true, message);
    }

    public static RateLimitResult deny(String message) {
        return new RateLimitResult(false, message);
    }

    // ── Accessors ────────────────────────────────────────────────────────────

    public boolean isAllowed() { return allowed; }
    public String  getMessage() { return message; }

    @Override
    public String toString() {
        return (allowed ? "[ALLOW] " : "[DENY]  ") + message;
    }
}
