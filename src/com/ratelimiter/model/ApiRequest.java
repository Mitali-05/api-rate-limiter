package com.ratelimiter.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Represents a single inbound API request.
 * Captures the originating user, target endpoint, and arrival timestamp.
 */
public final class ApiRequest {

    private final User    user;
    private final String  endpoint;
    private final Instant timestamp;

    public ApiRequest(User user, String endpoint) {
        this.user      = Objects.requireNonNull(user, "user must not be null");
        this.endpoint  = Objects.requireNonNull(endpoint, "endpoint must not be null");
        this.timestamp = Instant.now();
    }

    public User    getUser()      { return user;      }
    public String  getEndpoint()  { return endpoint;  }
    public Instant getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return "ApiRequest{user=" + user.getUserId()
            + ", endpoint=" + endpoint
            + ", time=" + timestamp + "}";
    }
}
