package org.superdesign.practice.ratelimiter;

public interface RateLimitAlgorithm {

    RateLimitResponse allow(String id);
}
