package com.ratelimiter.main;

import com.ratelimiter.model.ApiRequest;
import com.ratelimiter.model.RateLimitResult;
import com.ratelimiter.model.User;
import com.ratelimiter.proxy.ApiProxy;
import com.ratelimiter.proxy.ApiService;
import com.ratelimiter.strategy.FixedWindowStrategy;
import com.ratelimiter.strategy.RateLimitStrategy;
import com.ratelimiter.strategy.SlidingWindowStrategy;

/**
 * Console simulation demonstrating:
 *   1. Fixed Window rate limiting
 *   2. Sliding Window rate limiting
 *   3. Multiple concurrent users with isolated limits
 *   4. Requests exceeding limits being denied (429)
 *   5. Transparent strategy swapping (Strategy pattern in action)
 *   6. Sliding window correctly allowing requests after the window slides
 */
public class RateLimiterSimulation {

    // ANSI colour codes for clear console output
    private static final String GREEN  = "\u001B[32m";
    private static final String RED    = "\u001B[31m";
    private static final String CYAN   = "\u001B[36m";
    private static final String YELLOW = "\u001B[33m";
    private static final String BOLD   = "\u001B[1m";
    private static final String RESET  = "\u001B[0m";

    public static void main(String[] args) throws InterruptedException {

        System.out.println(CYAN + BOLD);
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║     API Rate Limiter — Java Design Patterns Simulation       ║");
        System.out.println("║     Patterns: Singleton · Proxy · Strategy                  ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println(RESET);

        runFixedWindowDemo();
        Thread.sleep(300);

        runSlidingWindowDemo();
        Thread.sleep(300);

        runMultiUserDemo();
        Thread.sleep(300);

        runSlidingWindowBoundaryAdvantageDemo();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Demo 1 — Fixed Window
    // ─────────────────────────────────────────────────────────────────────────
    private static void runFixedWindowDemo() {
        printHeader("DEMO 1: Fixed Window — 5 requests per 5 seconds");

        RateLimitStrategy strategy = new FixedWindowStrategy(5, 5000);
        ApiService        proxy    = new ApiProxy(strategy);
        User              alice    = new User("alice", "Alice Smith");

        for (int i = 1; i <= 8; i++) {
            RateLimitResult result = proxy.handleRequest(new ApiRequest(alice, "/api/data"));
            printResult(i, alice.getName(), result);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Demo 2 — Sliding Window
    // ─────────────────────────────────────────────────────────────────────────
    private static void runSlidingWindowDemo() {
        printHeader("DEMO 2: Sliding Window — 5 requests per 5 seconds");

        RateLimitStrategy strategy = new SlidingWindowStrategy(5, 5000);
        ApiService        proxy    = new ApiProxy(strategy);
        User              bob      = new User("bob", "Bob Jones");

        for (int i = 1; i <= 8; i++) {
            RateLimitResult result = proxy.handleRequest(new ApiRequest(bob, "/api/data"));
            printResult(i, bob.getName(), result);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Demo 3 — Multiple users, fully isolated per-user limits
    // ─────────────────────────────────────────────────────────────────────────
    private static void runMultiUserDemo() {
        printHeader("DEMO 3: Multiple Users — 3 requests per 10 seconds each");

        RateLimitStrategy strategy = new SlidingWindowStrategy(3, 10_000);
        ApiService        proxy    = new ApiProxy(strategy);

        User alice = new User("user-alice", "Alice");
        User bob   = new User("user-bob",   "Bob");
        User carol = new User("user-carol", "Carol");

        // Interleaved requests across three users
        sendRequest(proxy, alice, "/api/orders",   1);
        sendRequest(proxy, bob,   "/api/products", 1);
        sendRequest(proxy, alice, "/api/orders",   2);
        sendRequest(proxy, carol, "/api/profile",  1);
        sendRequest(proxy, bob,   "/api/products", 2);
        sendRequest(proxy, alice, "/api/orders",   3);
        sendRequest(proxy, alice, "/api/orders",   4);   // Alice hits limit
        sendRequest(proxy, bob,   "/api/products", 3);
        sendRequest(proxy, carol, "/api/profile",  2);
        sendRequest(proxy, bob,   "/api/products", 4);   // Bob hits limit
        sendRequest(proxy, carol, "/api/profile",  3);
        sendRequest(proxy, carol, "/api/profile",  4);   // Carol hits limit
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Demo 4 — Sliding Window recovers correctly after window slides
    //   Proves the algorithm is truly sliding (not fixed-bucket).
    //   Uses a short 2-second window to keep the demo fast.
    // ─────────────────────────────────────────────────────────────────────────
    private static void runSlidingWindowBoundaryAdvantageDemo() throws InterruptedException {
        printHeader("DEMO 4: Sliding Window — auto-recovery after window slides");

        RateLimitStrategy strategy = new SlidingWindowStrategy(3, 2000);
        ApiService        proxy    = new ApiProxy(strategy);
        User              dave     = new User("dave", "Dave");

        System.out.println(YELLOW + "  → Sending 3 requests (should all be ALLOWED)..." + RESET);
        for (int i = 1; i <= 3; i++) {
            printResult(i, dave.getName(), proxy.handleRequest(new ApiRequest(dave, "/api/stats")));
        }

        System.out.println(YELLOW + "  → Sending 2 more immediately (should be DENIED)..." + RESET);
        for (int i = 4; i <= 5; i++) {
            printResult(i, dave.getName(), proxy.handleRequest(new ApiRequest(dave, "/api/stats")));
        }

        System.out.println(YELLOW + "  → Sleeping 2.1 seconds for window to slide forward..." + RESET);
        Thread.sleep(2100);

        System.out.println(YELLOW + "  → Sending 2 fresh requests after slide (should be ALLOWED)..." + RESET);
        for (int i = 6; i <= 7; i++) {
            printResult(i, dave.getName(), proxy.handleRequest(new ApiRequest(dave, "/api/stats")));
        }

        System.out.println();
        System.out.println(CYAN + "  Simulation complete." + RESET);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Helpers
    // ─────────────────────────────────────────────────────────────────────────

    private static void sendRequest(ApiService proxy, User user, String endpoint, int seq) {
        RateLimitResult result = proxy.handleRequest(new ApiRequest(user, endpoint));
        printResult(seq, user.getName(), result);
    }

    private static void printResult(int seq, String userName, RateLimitResult result) {
        String color  = result.isAllowed() ? GREEN : RED;
        String status = result.isAllowed() ? "ALLOWED" : "DENIED ";
        System.out.printf("%s  [%s] #%-2d %-8s → %s%n%s",
            color, status, seq, userName, result.getMessage(), RESET);
    }

    private static void printHeader(String title) {
        System.out.println(CYAN + "\n┌─ " + title + " ─┐" + RESET);
    }
}
