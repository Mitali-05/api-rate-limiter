package com.ratelimiter.main;

import com.ratelimiter.model.ApiRequest;
import com.ratelimiter.model.RateLimitResult;
import com.ratelimiter.model.User;
import com.ratelimiter.proxy.ApiProxy;
import com.ratelimiter.proxy.ApiService;
import com.ratelimiter.strategy.SlidingWindowStrategy;

import java.util.Map;

/**
 * ADVANCED: Per-endpoint rate limiting.
 *
 * Different endpoints have different risk profiles and usage patterns:
 *   /api/login   → aggressive limit (prevent brute-force / credential stuffing)
 *   /api/data    → moderate limit   (standard API usage)
 *   /api/health  → generous limit   (used by monitoring / load balancers)
 *
 * We achieve this by maintaining a Map<endpoint, ApiService>, where each
 * proxy is configured with its own strategy instance (and thus its own
 * independent per-user state store).
 *
 * No changes to any existing class are required — a direct demonstration
 * of the Open/Closed Principle.
 */
public class PerEndpointSimulation {

    private static final String GREEN = "\u001B[32m";
    private static final String RED   = "\u001B[31m";
    private static final String CYAN  = "\u001B[36m";
    private static final String RESET = "\u001B[0m";

    public static void main(String[] args) {

        // Each endpoint gets its own proxy with independent limits
        Map<String, ApiService> endpointProxies = Map.of(
            "/api/login",  new ApiProxy(new SlidingWindowStrategy(3,  10_000)),
            "/api/data",   new ApiProxy(new SlidingWindowStrategy(10, 10_000)),
            "/api/health", new ApiProxy(new SlidingWindowStrategy(50, 10_000))
        );

        User eve = new User("eve", "Eve");

        System.out.println(CYAN + "\n── Per-Endpoint Rate Limiting Demo ──" + RESET);

        System.out.println("\nHammering /api/login (limit: 3/10s) — testing brute-force protection:");
        for (int i = 1; i <= 5; i++) {
            ApiRequest      req    = new ApiRequest(eve, "/api/login");
            RateLimitResult result = endpointProxies.get("/api/login").handleRequest(req);
            printResult("/login ", i, result);
        }

        System.out.println("\nNormal /api/data requests (limit: 10/10s) — should still flow freely:");
        for (int i = 1; i <= 4; i++) {
            ApiRequest      req    = new ApiRequest(eve, "/api/data");
            RateLimitResult result = endpointProxies.get("/api/data").handleRequest(req);
            printResult("/data  ", i, result);
        }

        System.out.println("\nHealth checks (limit: 50/10s) — monitoring unaffected:");
        for (int i = 1; i <= 3; i++) {
            ApiRequest      req    = new ApiRequest(eve, "/api/health");
            RateLimitResult result = endpointProxies.get("/api/health").handleRequest(req);
            printResult("/health", i, result);
        }
    }

    private static void printResult(String endpoint, int seq, RateLimitResult result) {
        String color  = result.isAllowed() ? GREEN : RED;
        String status = result.isAllowed() ? "ALLOWED" : "DENIED ";
        System.out.printf("%s  [%s] %s #%d → %s%n%s",
            color, status, endpoint, seq, result.getMessage(), RESET);
    }
}
