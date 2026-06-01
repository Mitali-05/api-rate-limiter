package com.ratelimiter.proxy;

import com.ratelimiter.model.ApiRequest;
import com.ratelimiter.model.RateLimitResult;
import com.ratelimiter.service.RateLimiterService;
import com.ratelimiter.strategy.RateLimitStrategy;

import java.util.logging.Logger;

/**
 * DESIGN PATTERN: Proxy
 * ──────────────────────
 * Intercepts every request before it reaches RealApiService.
 * Acts as a gatekeeper: checks the rate limit and either:
 *   - Forwards the request to the real service (if allowed), or
 *   - Returns a 429-style denial immediately (if rate limit exceeded).
 *
 * WHY PROXY (not Decorator)?
 *   Both patterns wrap an object. The distinction is INTENT:
 *   - Proxy    = control access  (authentication, rate limiting, circuit breaking)
 *   - Decorator = add behaviour  (logging, compression, caching)
 *   Rate limiting is access control. Proxy is the semantically correct choice.
 *
 * EXECUTION FLOW:
 *   Client → ApiProxy.handleRequest()
 *              → RateLimiterService.checkRequest()   [Singleton]
 *                  → RateLimitStrategy.isAllowed()   [Strategy]
 *              → if allowed: RealApiService.handleRequest()
 *              → if denied:  return RateLimitResult.deny()
 */
public class ApiProxy implements ApiService {

    private static final Logger log = Logger.getLogger(ApiProxy.class.getName());

    private final ApiService         realService;
    private final RateLimiterService limiter;
    private final RateLimitStrategy  strategy;

    public ApiProxy(RateLimitStrategy strategy) {
        this.realService = new RealApiService();
        this.limiter     = RateLimiterService.getInstance();  // Singleton
        this.strategy    = strategy;
    }

    @Override
    public RateLimitResult handleRequest(ApiRequest request) {
        log.info(String.format("[Proxy] Intercepted: user=%s endpoint=%s",
            request.getUser().getUserId(), request.getEndpoint()));

        // Gate check: Singleton service + injected Strategy make the decision
        RateLimitResult result = limiter.checkRequest(request, strategy);

        if (result.isAllowed()) {
            // Forward to real service only when the gate passes
            return realService.handleRequest(request);
        } else {
            // Short-circuit: return denial without touching real service
            return result;
        }
    }
}
