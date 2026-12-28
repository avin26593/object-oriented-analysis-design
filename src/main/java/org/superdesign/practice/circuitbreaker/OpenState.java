package org.superdesign.practice.circuitbreaker;

import java.time.Clock;

public class OpenState implements CbState {

    private final CircuitBreaker context;
    private final long retryAfterEpochMillis;
    private final Clock clock;

    OpenState(CircuitBreaker context, Clock clock) {
        this.context = context;
        this.clock = clock;
        this.retryAfterEpochMillis = clock.millis() + context.getCbConfig().getWaitDurationInOpenState().toMillis();
    }

    @Override
    public StateType getType() {
        return StateType.OPEN;
    }

    @Override
    public CbState acquirePermission() {
        if (clock.millis() < retryAfterEpochMillis) {
            return null;
        }
        CbState stateNext = context.transitionToHalfOpenState(this);
        if (stateNext.getType() == StateType.OPEN) {
            return null;
        }

        return stateNext.acquirePermission();
    }

    @Override
    public void onSuccess() {
        /* NO OP*/
    }

    @Override
    public void onError() {
        /* NO OP*/
    }
}
