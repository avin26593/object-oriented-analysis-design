package org.superdesign.practice.circuitbreaker;

import java.util.concurrent.atomic.AtomicInteger;

public class HalfOpenState implements CbState {

    private final CircuitBreaker context;
    private final AtomicInteger permittedCalls;
    private final SlidingWindow trialWindow;
    private final int maxTrialCalls;

    HalfOpenState(CircuitBreaker context) {
        this.context = context;
        this.maxTrialCalls = context.getConfig().getPermittedCallsInHalfOpenState();
        this.permittedCalls = new AtomicInteger(maxTrialCalls);
        this.trialWindow = new CountBasedSlidingWindow(maxTrialCalls, maxTrialCalls);
    }

    @Override
    public StateType getType() {
        return StateType.HALF_OPEN;
    }

    @Override
    public CbState acquirePermission() {
        int current = permittedCalls.getAndUpdate(val -> val > 0 ? val - 1 : val);
        return current > 0 ? this : null;
    }

    @Override
    public void onSuccess() {
        completeTrialIfDone(trialWindow.recordSuccess());
    }

    @Override
    public void onError() {
        completeTrialIfDone(trialWindow.recordFailure());
    }

    private void completeTrialIfDone(float failureRate) {
        if (failureRate == SlidingWindow.NOT_ENOUGH_CALLS) {
            return; // trials still pending
        }
        if (context.getCbConfig().isThresholdBreached(failureRate)) {
            context.transitionToOpenState(this);
        } else {
            context.transitionToClosedState(this);
        }
    }
}
