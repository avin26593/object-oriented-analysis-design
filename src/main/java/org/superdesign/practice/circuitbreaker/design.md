# Circuit Breaker — Design Notes

Wraps outbound HTTP calls with minimal overhead so a failing downstream service doesn't drag down callers.

## Functional Requirements

- **States:** `CLOSED`, `OPEN`, `HALF_OPEN`
- **Configurable:** Thresholds, window size, wait duration, and half-open trial limit
- **Fail fast:** Reject requests immediately while `OPEN` without calling downstream
- **Automatic recovery:** Move from `OPEN` to `HALF_OPEN` lazily on incoming requests once the wait window passes (no cron or background jobs)
- **Failure classification:** Separate business errors (e.g., 4xx / bad input) from real server failures (timeouts, 5xx)

## Non-Functional Requirements

- **Thread safety:** Lakhs of threads may storm the breaker at once; thresholds and half-open trial limits should hold accurately under heavy contention
- **High throughput, low latency:** Lock-free hot path where possible (e.g., CAS for state flips) and fine-grained locking only where needed—don't serialize API calls behind a single lock
- **Extensible:** Easy to plug in new tracking or windowing algorithms without rewriting core logic

## Domain Modeling

Aiming for the middle ground between over-engineering (a class for everything) and anemic modeling (one bloated `CircuitBreaker` class).

| Component | Kind | Role |
| :--- | :--- | :--- |
| `CircuitBreaker` | Entity | Core orchestrator—holds current state and coordinates execution |
| `State` | Entity (interface) | `Closed`, `Open`, `HalfOpen`—each owns its own permission and transition rules |
| `Configuration` | Value Object | Immutable bundle of settings; keeps constructors clean and reusable |
| `SlidingWindow` | Entity (interface) | Tracks recent call outcomes; pluggable for count-based or time-based algorithms |
| `FailurePredicate` | Functional interface | Decides what counts as a failure vs. an ignored business exception |
| `EventListener` | Entity (interface) | Notifies logging/metrics on state transitions without coupling them to core logic |
| `Clock` | Dependency | Injected (`java.time.Clock`) so time-based transitions are unit-testable without sleeps |
| `failureCount`, `totalCalls` | Fields | Plain counters encapsulated inside `SlidingWindow` |
