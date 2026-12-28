package org.superdesign.practice.circuitbreaker;

public class CountBasedSlidingWindow implements SlidingWindow {
    private final boolean[] ringBuffer;
    private final int windowSize;
    private final int minCalls;
    private int head = 0;
    private int totalCalls = 0;
    private int failureCalls = 0;

    public CountBasedSlidingWindow(int windowSize, int minCalls) {
        this.windowSize = windowSize;
        this.minCalls = minCalls;
        ringBuffer = new boolean[windowSize];
    }


    @Override
    public synchronized float recordSuccess() {
        record(false);
        return getFailureRate();
    }

    @Override
    public synchronized float recordFailure() {
        record(true);
        return getFailureRate();
    }

    @Override
    public synchronized float getFailureRate() {
        if (totalCalls < minCalls) {
            return NOT_ENOUGH_CALLS;
        }
        return failureCalls * 100f / totalCalls;


    }

    private void record(boolean isFailure) {
        if (totalCalls < windowSize) {
            totalCalls++;

        } else {
            if (ringBuffer[head]) {
                failureCalls--;
            }
        }

        ringBuffer[head] = isFailure;

        if (isFailure) {
            failureCalls++;
        }

        head = (head + 1) % windowSize;
    }
}
