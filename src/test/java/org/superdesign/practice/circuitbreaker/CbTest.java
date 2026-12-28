package org.superdesign.practice.circuitbreaker;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.superdesign.practice.utilities.MutableClock;
import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class CbTest {
    private MutableClock clock;
    private CircuitBreaker cb;
    private List<String> transitions;

    @BeforeEach
    void setUp() {
        clock = new MutableClock(Instant.parse("2026-01-01T00:00:00Z"));
        transitions = new ArrayList<>();

        CircuitBreakerConfig config = CircuitBreakerConfig.builder()
                .failureRateThreshold(50.0f)              // Trip at >= 50% failures
                .slidingWindowSize(4)                     // Track last 4 calls
                .minCalls(4)                  // Need at least 4 calls before tripping
                .waitDurationInOpenState(Duration.ofSeconds(10))
                .permittedCallsInHalfOpenState(2)         // Allow 2 trial calls
                .recordExceptionPredicate(ex -> !(ex instanceof IllegalArgumentException))
                .build();

        cb = new CircuitBreaker("payment-api", config, clock);
        cb.addListener((name, from, to) -> transitions.add(from + "->" + to));

    }

    @Test
    void staysClosed_whenBelowMinCalls() {
        for (int i = 0; i < 3; i++ ) {
            assertThrows(RuntimeException.class, () -> cb.execute(() -> {throw new RuntimeException("500");}) );
        }

        assertEquals(StateType.CLOSED, cb.getState());
        assertTrue(transitions.isEmpty());
    }

    @Test
    void tripsToOpen_whenFailureThresholdBreached_andFailsFast() {
        // 2 successes, 2 failures = 50% failure rate -> trips to OPEN
        cb.execute(() -> "ok");
        cb.execute(() -> "ok");
        assertThrows(RuntimeException.class, () -> cb.execute(() -> { throw new RuntimeException("500"); }));
        assertThrows(RuntimeException.class, () -> cb.execute(() -> { throw new RuntimeException("500"); }));

        assertEquals(StateType.OPEN, cb.getState());
        assertEquals(List.of("CLOSED->OPEN"), transitions);

        // Verify fail-fast: supplier must NOT be invoked while OPEN
        AtomicInteger downstreamCalls = new AtomicInteger(0);
        assertThrows(CbOpenException.class, () -> cb.execute(() -> {
            downstreamCalls.incrementAndGet();
            return "should not run";
        }));
        assertEquals(0, downstreamCalls.get());
    }
}
