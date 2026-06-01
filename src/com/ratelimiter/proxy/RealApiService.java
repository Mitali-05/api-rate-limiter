package com.ratelimiter.proxy;

import com.ratelimiter.model.ApiRequest;
import com.ratelimiter.model.RateLimitResult;

import java.util.logging.Logger;

/**
 * DESIGN PATTERN: Proxy — Real Subject
 * ──────────────────────────────────────
 * Contains actual business logic. It is NEVER called directly by the client.
 * Only the ApiProxy routes allowed requests here after the rate-limit gate passes.
 *
 * In a real system this would:
 *   - Query a database
 *   - Call downstream microservices
 *   - Compute and return a business response
 *
 * Key benefit: RealApiService has ZERO awareness of rate limiting.
 * It stays clean, focused, and easy to test in isolation.
 */
public class RealApiService implements ApiService {

    private static final Logger log = Logger.getLogger(RealApiService.class.getName());

    @Override
    public RateLimitResult handleRequest(ApiRequest request) {
        String userId   = request.getUser().getUserId();
        String endpoint = request.getEndpoint();

        log.info(String.format("[RealService] Processing: user=%s endpoint=%s", userId, endpoint));

        // Simulate actual business processing
        return RateLimitResult.allow(
            String.format("HTTP 200 OK | user=%-12s | endpoint=%-18s | data=<response_payload>",
                userId, endpoint)
        );
    }
}
