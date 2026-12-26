package com.resumeanalyzer.support;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SlidingWindowRateLimiterTest {

    @Test
    void allowsUpToTheLimitThenBlocksWithRetryTime() {
        long[] now = {0};
        var limiter = new SlidingWindowRateLimiter(2, Duration.ofHours(1), () -> now[0]);

        assertThat(limiter.tryAcquire("jane")).isZero();
        assertThat(limiter.tryAcquire("jane")).isZero();
        assertThat(limiter.tryAcquire("jane")).isEqualTo(3600);
    }

    @Test
    void usersHaveIndependentLimits() {
        var limiter = new SlidingWindowRateLimiter(1, Duration.ofHours(1), () -> 0L);
        assertThat(limiter.tryAcquire("a")).isZero();
        assertThat(limiter.tryAcquire("b")).isZero();
    }

    @Test
    void windowSlidesSoOldRequestsStopCounting() {
        long[] now = {0};
        var limiter = new SlidingWindowRateLimiter(1, Duration.ofHours(1), () -> now[0]);
        assertThat(limiter.tryAcquire("a")).isZero();
        now[0] = 1_800_000; // 30 minutes later: still blocked, 30 minutes to wait
        assertThat(limiter.tryAcquire("a")).isEqualTo(1800);
        now[0] = 3_600_000; // a full hour after the first request
        assertThat(limiter.tryAcquire("a")).isZero();
    }

    @Test
    void rejectsNonPositiveLimit() {
        assertThatThrownBy(() -> new SlidingWindowRateLimiter(0, Duration.ofHours(1)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
