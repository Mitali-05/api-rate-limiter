package com.ratelimiter.model;

import java.util.Objects;

/**
 * Represents an API client/user.
 * Immutable by design — userId is the stable identity key.
 */
public final class User {

    private final String userId;
    private final String name;

    public User(String userId, String name) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("userId must not be null or blank");
        }
        this.userId = userId;
        this.name   = name;
    }

    public String getUserId() { return userId; }
    public String getName()   { return name;   }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        return userId.equals(((User) o).userId);
    }

    @Override
    public int hashCode() { return Objects.hash(userId); }

    @Override
    public String toString() { return "User[" + userId + " / " + name + "]"; }
}
