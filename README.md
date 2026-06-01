# API Rate Limiter

An API Rate Limiter built in Java, demonstrating real-world usage of three core design patterns: **Singleton**, **Proxy**, and **Strategy**.

---

## Features

- Limit API requests per user within a configurable time window
- Two algorithms: **Fixed Window** and **Sliding Window Log**
- Per-user, per-endpoint isolated tracking
- Thread-safe with `ConcurrentHashMap` and double-checked locking
- Clean allow / deny responses with HTTP-style status messages
- Console-based simulation with colour-coded output

---

## Design Patterns Used

| Pattern | Where | Why |
|---|---|---|
| **Singleton** | `RateLimiterService` | Single global instance ensures all proxies share the same request state |
| **Proxy** | `ApiProxy` | Intercepts every request before the real service; keeps business logic rate-limit-unaware |
| **Strategy** | `RateLimitStrategy` + implementations | Swap algorithms at runtime without changing any other class (Open/Closed Principle) |

---

## Project Structure

```
src/
└── com/ratelimiter/
    ├── model/
    │   ├── User.java                   Immutable user identity
    │   ├── ApiRequest.java             Request value object (user + endpoint + timestamp)
    │   └── RateLimitResult.java        Allow/deny result with factory methods
    │
    ├── strategy/
    │   ├── RateLimitStrategy.java      Strategy interface
    │   ├── FixedWindowStrategy.java    Fixed bucket — O(1) memory per user
    │   └── SlidingWindowStrategy.java  Sliding log — eliminates boundary burst
    │
    ├── service/
    │   └── RateLimiterService.java     Singleton orchestrator
    │
    ├── proxy/
    │   ├── ApiService.java             Subject interface (Proxy pattern)
    │   ├── RealApiService.java         Real service — zero rate-limit awareness
    │   └── ApiProxy.java               Proxy gatekeeper
    │
    └── main/
        ├── RateLimiterSimulation.java  Main demo — 4 scenarios
        └── PerEndpointSimulation.java  Advanced per-endpoint limits demo
```

---

## Execution Flow

```
Client
  └─► ApiProxy.handleRequest(request)              ← Proxy Pattern
        └─► RateLimiterService.checkRequest()       ← Singleton Pattern
              └─► RateLimitStrategy.isAllowed()     ← Strategy Pattern
                    ├─ true  → RealApiService → HTTP 200 OK
                    └─ false → RateLimitResult.deny() → HTTP 429
```

---

## Algorithms

### Fixed Window
Divides time into fixed-size buckets. Counts requests per bucket per user. Simple and memory-efficient (`O(1)` per user).

**Weakness:** A user can send `maxRequests` at the end of window N and `maxRequests` again at the start of window N+1 — effectively doubling their rate at the boundary.

### Sliding Window Log
Maintains a queue of request timestamps per user. On each request, evicts timestamps older than `windowSizeMs` and checks the remaining count.

**Advantage:** No boundary burst. At any moment, looking back exactly `windowSizeMs`, the user has sent at most `maxRequests`.

**Trade-off:** `O(maxRequests)` memory per user vs `O(1)` for Fixed Window.

---

## Sample Output

```
┌─ DEMO 1: Fixed Window — 5 requests per 5 seconds ─┐
  [ALLOWED] #1  Alice → HTTP 200 | user=alice | endpoint=/api/data
  [ALLOWED] #2  Alice → HTTP 200 | user=alice | endpoint=/api/data
  [ALLOWED] #3  Alice → HTTP 200 | user=alice | endpoint=/api/data
  [ALLOWED] #4  Alice → HTTP 200 | user=alice | endpoint=/api/data
  [ALLOWED] #5  Alice → HTTP 200 | user=alice | endpoint=/api/data
  [DENIED]  #6  Alice → HTTP 429 | RATE LIMIT EXCEEDED
  [DENIED]  #7  Alice → HTTP 429 | RATE LIMIT EXCEEDED
  [DENIED]  #8  Alice → HTTP 429 | RATE LIMIT EXCEEDED

┌─ DEMO 3: Multiple Users — 3 requests per 10 seconds each ─┐
  [ALLOWED] #1  Alice  → HTTP 200 | endpoint=/api/orders
  [ALLOWED] #1  Bob    → HTTP 200 | endpoint=/api/products
  [ALLOWED] #2  Alice  → HTTP 200 | endpoint=/api/orders
  [ALLOWED] #3  Alice  → HTTP 200 | endpoint=/api/orders
  [DENIED]  #4  Alice  → HTTP 429 | RATE LIMIT EXCEEDED
  [ALLOWED] #3  Bob    → HTTP 200 | endpoint=/api/products
  [DENIED]  #4  Bob    → HTTP 429 | RATE LIMIT EXCEEDED
```

---

## Thread Safety Notes

| Mechanism | Purpose |
|---|---|
| `ConcurrentHashMap` | Lock-free concurrent reads on user state maps |
| `synchronized` on `isAllowed()` | Prevents race conditions on timestamp log read-modify-write |
| `volatile` + double-checked lock | Safe lazy singleton initialization under concurrent access |

---

## Tech Stack

| | |
|---|---|
| Language | Java 11+ |
| Dependencies | None |
| Build | Plain `javac` or Eclipse |
| Patterns | Singleton, Proxy, Strategy (GoF) |
| Algorithms | Fixed Window, Sliding Window Log |
