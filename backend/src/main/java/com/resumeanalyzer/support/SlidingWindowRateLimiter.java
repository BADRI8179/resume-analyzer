package com.resumeanalyzer.support;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;

/**
 * In-memory sliding-window rate limiter keyed by an arbitrary string (here: user email).
 * Pure Java, no Spring, so it is easy to unit test. Fine for a single instance; a multi-instance
 * deployment would move this to Redis.
 */
public final class SlidingWindowRateLimiter {

    private final int maxRequests;
    private final long windowMillis;
    private final LongSupplier clock;
    private final Map<String, Deque<Long>> hits = new ConcurrentHashMap<>();

    public SlidingWindowRateLimiter(int maxRequests, Duration window) {
        this(maxRequests, window, System::currentTimeMillis);
    }

    public SlidingWindowRateLimiter(int maxRequests, Duration window, LongSupplier clock) {
        if (maxRequests < 1) throw new IllegalArgumentException("maxRequests must be at least 1");
        this.maxRequests = maxRequests;
        this.windowMillis = window.toMillis();
        this.clock = clock;
    }

    /**
     * Records a request for the key if allowed.
     *
     * @return 0 when the request is allowed, otherwise the number of seconds until it would be.
     */
    public long tryAcquire(String key) {
        long now = clock.getAsLong();
        Deque<Long> window = hits.computeIfAbsent(key, k -> new ArrayDeque<>());
        synchronized (window) {
            while (!window.isEmpty() && now - window.peekFirst() >= windowMillis) {
                window.pollFirst();
            }
            if (window.size() >= maxRequests) {
                long waitMillis = windowMillis - (now - window.peekFirst());
                return Math.max(1, (waitMillis + 999) / 1000);
            }
            window.addLast(now);
            return 0;
        }
    }

    public int maxRequests() {
        return maxRequests;
    }
}
