package com.resumeanalyzer.service;

import com.resumeanalyzer.exception.ApiException;
import com.resumeanalyzer.support.SlidingWindowRateLimiter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Duration;

/** Caps how many AI requests one user can make per hour, protecting the free-tier AI quota. */
@Service
public class RateLimitService {

    private final SlidingWindowRateLimiter limiter;

    public RateLimitService(@Value("${app.rate-limit.ai-per-hour:20}") int perHour) {
        this.limiter = new SlidingWindowRateLimiter(Math.max(1, perHour), Duration.ofHours(1));
    }

    /** Throws 429 with a human-readable wait time when the user is over the limit. */
    public void checkAiAllowed(String userEmail) {
        long retryAfterSeconds = limiter.tryAcquire(userEmail);
        if (retryAfterSeconds > 0) {
            long minutes = Math.max(1, (retryAfterSeconds + 59) / 60);
            throw new ApiException(
                    "You've reached the limit of " + limiter.maxRequests() + " AI requests per hour. Try again in about "
                            + minutes + " minute" + (minutes == 1 ? "" : "s") + ".",
                    HttpStatus.TOO_MANY_REQUESTS);
        }
    }
}
