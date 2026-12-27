package com.deliveriq.tms;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;

/** Sliding-window rate limiter enforcing <= 30 requests/minute against the TMS sandbox. */
@Component
public class TmsRateLimiter {
    private final int maxRequestsPerMinute;
    private final Clock clock;
    private final Deque<Instant> timestamps = new ArrayDeque<>();

    public TmsRateLimiter() {
        this(30, Clock.systemUTC());
    }

    public TmsRateLimiter(int maxRequestsPerMinute, Clock clock) {
        this.maxRequestsPerMinute = maxRequestsPerMinute;
        this.clock = clock;
    }

    public synchronized boolean tryAcquire() {
        evictOld();
        if (timestamps.size() >= maxRequestsPerMinute) {
            return false;
        }
        timestamps.addLast(clock.instant());
        return true;
    }

    public synchronized Duration waitTimeUntilNextSlot() {
        evictOld();
        if (timestamps.size() < maxRequestsPerMinute) {
            return Duration.ZERO;
        }
        Instant oldest = timestamps.peekFirst();
        Instant expires = oldest.plusSeconds(60);
        Duration remaining = Duration.between(clock.instant(), expires);
        return remaining.isNegative() ? Duration.ZERO : remaining;
    }

    private void evictOld() {
        Instant cutoff = clock.instant().minusSeconds(60);
        while (!timestamps.isEmpty() && !timestamps.peekFirst().isAfter(cutoff)) {
            timestamps.pollFirst();
        }
    }
}
