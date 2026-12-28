package org.superdesign.practice.circuitbreaker;

import java.time.Clock;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

public class CircuitBreaker {

    private final String name;
    private final CircuitBreakerConfig cbConfig;
    private final Clock clock;
    private final AtomicReference<CbState> stateRef;
    private final List<StateChangeListener> listeners = new CopyOnWriteArrayList<>();

    public CircuitBreaker(String name, CircuitBreakerConfig config) {
        this(name, config, Clock.systemUTC());
    }

    public CircuitBreaker(String name, CircuitBreakerConfig config, Clock clock) {
        this.name = name;
        this.cbConfig = config;
        this.clock = clock;
        this.stateRef = new AtomicReference<>(new ClosedState(this));
    }

    public <T> T execute (Supplier<T> supplier) {
        CbState activeState = stateRef.get();
        if (activeState == null) {
            throw new CbOpenException(name);
        }
        T result;
        try {
            result = supplier.get();
        } catch (Throwable ex) {
            if (cbConfig.getRecordExceptionPredicate().test(ex)) {
                activeState.onError();
            } else {
                activeState.onSuccess();
            }
            throw ex;
        }
        activeState.onSuccess();
        return result;
    }

    public CircuitBreakerConfig getCbConfig() {
        return cbConfig;
    }

    public void transitionToOpenState(CbState currentState) {
        transition(currentState, new OpenState(this, clock));

    }

    public CbState transitionToHalfOpenState(CbState state) {
       return transition(state, new HalfOpenState(this));

    }

    public void transitionToClosedState(CbState state) {
        transition(state, new ClosedState(this));

    }

    public void addListener(StateChangeListener listener) {
        listeners.add(listener);
    }

    private CbState transition(CbState current, CbState expected) {
        CbState witness = stateRef.compareAndExchange(current, expected);
        if (witness == expected) {
            for (StateChangeListener listener : listeners) {
                listener.onStateChange(name, current.getType(), expected.getType());
            }
            return expected;
        }
        return witness;
    }

    public CbState getCurrentState() {
        return stateRef.get();
    }

    public StateType getState() {
        return stateRef.get().getType();
    }

    public CircuitBreakerConfig getConfig() {
        return cbConfig;
    }


}
