package org.superdesign.practice.ratelimiter;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class RateLimiterTest {

    @Test
    void sampleTypesExist() {
        assertNotNull(RateLimiter.class);
        assertNotNull(RateLimiterDriver.class);
        assertNotNull(RateLimitConfig.class);
        assertNotNull(RateLimitResponse.class);
        assertNotNull(RateLimitAlgorithm.class);
    }
}
