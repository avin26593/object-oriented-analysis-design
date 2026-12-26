package org.superdesign.practice.ratelimiter;

public class RateLimitConfig {

    private final String algorithmName;

    public RateLimitConfig(String algorithmName) {
        this.algorithmName = algorithmName;
    }

    public String getAlgorithmName() {
        return algorithmName;
    }
}
