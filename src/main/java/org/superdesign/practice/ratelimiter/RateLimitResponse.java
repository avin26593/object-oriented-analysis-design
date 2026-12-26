package org.superdesign.practice.ratelimiter;

public class RateLimitResponse {

    private final boolean allowed;
    private final int remainingQuota;
    private final long retryAfterMillis;

    public RateLimitResponse(boolean allowed, int remainingQuota, long retryAfterMillis) {
        this.allowed = allowed;
        this.remainingQuota = remainingQuota;
        this.retryAfterMillis = retryAfterMillis;
    }

    public boolean isAllowed() {
        return allowed;
    }

    public int getRemainingQuota() {
        return remainingQuota;
    }

    public long getRetryAfterMillis() {
        return retryAfterMillis;
    }
}
