package org.superdesign.practice.circuitbreaker;

public class CbOpenException extends RuntimeException {
    public CbOpenException(String name) {
        super("Cb "+ name + " is OPEN and not permitting calls");
    }
}
