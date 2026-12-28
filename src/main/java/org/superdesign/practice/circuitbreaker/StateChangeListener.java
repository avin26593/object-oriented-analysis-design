package org.superdesign.practice.circuitbreaker;

@FunctionalInterface
public interface StateChangeListener {
    void onStateChange(String name, StateType from, StateType to);
}
