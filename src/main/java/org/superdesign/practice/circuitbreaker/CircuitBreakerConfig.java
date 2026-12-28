package org.superdesign.practice.circuitbreaker;

import java.time.Duration;
import java.util.function.Predicate;

public final class CircuitBreakerConfig {

    private final float failureRateThreshold;
    private final int slidingWindowSize;
    private final int minCalls;
    private final Duration waitDurationInOpenState;
    private final int permittedCallsInHalfOpenState;
    private final Predicate<Throwable> recordExceptionPredicate;

    public CircuitBreakerConfig(Builder builder) {
        this.failureRateThreshold = builder.failureRateThreshold;
        this.slidingWindowSize = builder.slidingWindowSize;
        this.minCalls = builder.minCalls;
        this.waitDurationInOpenState = builder.waitDurationInOpenState;
        this.permittedCallsInHalfOpenState = builder.permittedCallsInHalfOpenState;
        this.recordExceptionPredicate = builder.recordExceptionPredicate;
    }

    public float getFailureRateThreshold() { return failureRateThreshold; }
    public int getSlidingWindowSize() { return slidingWindowSize; }
    public int getMinimumNumberOfCalls() { return minCalls; }
    public Duration getWaitDurationInOpenState() { return waitDurationInOpenState; }
    public int getPermittedCallsInHalfOpenState() { return permittedCallsInHalfOpenState; }
    public Predicate<Throwable> getRecordExceptionPredicate() { return recordExceptionPredicate; }

    public boolean isThresholdBreached(float failureRate) {
        return failureRate >= failureRateThreshold;
    }

    public static Builder builder() { return new Builder(); };

    public static class Builder {

        private float failureRateThreshold = 50.0f;
        private int slidingWindowSize = 100;
        private int minCalls = 20;
        private Duration waitDurationInOpenState = Duration.ofSeconds(30);
        private int permittedCallsInHalfOpenState = 5;
        private Predicate<Throwable> recordExceptionPredicate = ex -> true;


        public Builder failureRateThreshold(float threshold) {
            if (threshold <= 0 || threshold > 100) throw new IllegalArgumentException("Threshold must be (0, 100]");
            this.failureRateThreshold = threshold;
            return this;
        }
        public Builder slidingWindowSize(int size) {
            if (size < 1) throw new IllegalArgumentException("Window size must be >= 1");
            this.slidingWindowSize = size;
            return this;
        }
        public Builder minCalls(int minCalls) {
            this.minCalls = minCalls;
            return this;
        }
        public Builder waitDurationInOpenState(Duration duration) {
            this.waitDurationInOpenState = duration;
            return this;
        }
        public Builder permittedCallsInHalfOpenState(int calls) {
            this.permittedCallsInHalfOpenState = calls;
            return this;
        }
        public Builder recordExceptionPredicate(Predicate<Throwable> predicate) {
            this.recordExceptionPredicate = predicate;
            return this;
        }
        public CircuitBreakerConfig build() {
            return new CircuitBreakerConfig(this);
        }

    }
}
