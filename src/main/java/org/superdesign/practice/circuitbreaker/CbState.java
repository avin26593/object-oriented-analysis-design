package org.superdesign.practice.circuitbreaker;

public interface CbState {
    StateType getType();
    CbState acquirePermission();
    void onSuccess();
    void onError();
}
