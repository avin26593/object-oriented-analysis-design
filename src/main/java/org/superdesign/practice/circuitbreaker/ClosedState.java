package org.superdesign.practice.circuitbreaker;

public class ClosedState implements CbState {

    private final CircuitBreaker cbContext;
    private final SlidingWindow slidingWindow;

    ClosedState(CircuitBreaker cb) {
        this.cbContext = cb;
        this.slidingWindow = new CountBasedSlidingWindow(cb.getCbConfig().getSlidingWindowSize(), cbContext.getCbConfig().getMinimumNumberOfCalls());
    }

    @Override
    public StateType getType() {
        return StateType.CLOSED;
    }

    @Override
    public CbState acquirePermission() {
        return this;
    }

    @Override
    public void onSuccess() {
        tripIfNeeded(slidingWindow.recordSuccess());
    }

    @Override
    public void onError() {
        tripIfNeeded(slidingWindow.recordFailure());
    }

    private void tripIfNeeded(float failureRate) {
        if (cbContext.getCbConfig().isThresholdBreached(failureRate)) {
            cbContext.transitionToOpenState(this);
        }
    }
}
