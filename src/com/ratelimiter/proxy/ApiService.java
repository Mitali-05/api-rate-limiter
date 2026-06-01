package com.ratelimiter.proxy;

import com.ratelimiter.model.ApiRequest;
import com.ratelimiter.model.RateLimitResult;

/**
 * DESIGN PATTERN: Proxy — Subject Interface
 * ──────────────────────────────────────────
 * Both RealApiService and ApiProxy implement this interface, making them
 * interchangeable from the client's perspective.
 *
 * The client never knows whether it's talking to the real service or a proxy —
 * it just calls handleRequest(). This is the power of the Proxy pattern.
 */
public interface ApiService {

    /**
     * Process an incoming API request.
     *
     * @param request the API request to handle
     * @return the result (allowed / denied / processed response)
     */
    RateLimitResult handleRequest(ApiRequest request);
}
