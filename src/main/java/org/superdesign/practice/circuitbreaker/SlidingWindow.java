package org.superdesign.practice.circuitbreaker;

public interface SlidingWindow {
    /** Returned while fewer than the minimum number of calls have been recorded. */
    float NOT_ENOUGH_CALLS = -1.0f;

    /** Records the outcome and returns the failure rate that includes it. */
    float recordSuccess();
    float recordFailure();
    float getFailureRate();
}
