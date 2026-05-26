package com.project.urlshortener.ratelimiter;

import com.project.urlshortener.exception.RateLimitExceededException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * Redis-backed sliding window rate limiter.
 *
 * DSA Concept: Sliding Window Counter algorithm.
 *
 * For each client key (IP or user), we maintain a counter in Redis
 * with a TTL equal to the window duration. When a request arrives:
 * 1. Increment the counter
 * 2. If it's a new key, set TTL to window duration
 * 3. If counter exceeds limit, reject with 429
 *
 * This approach is O(1) per request and horizontally scalable
 * since Redis is the single source of truth across all instances.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RateLimiterService {

    private static final String RATE_LIMIT_PREFIX = "rate:";
    private static final Duration WINDOW_DURATION = Duration.ofMinutes(1);

    private final RedisTemplate<String, String> redisTemplate;

    @Value("${rate-limit.requests-per-minute}")
    private int requestsPerMinute;

    @Value("${rate-limit.login-attempts-per-minute}")
    private int loginAttemptsPerMinute;

    /**
     * Checks and enforces API rate limit for the given key.
     *
     * @param key   unique identifier (IP address or user email)
     * @param limit max allowed requests in the window
     * @throws RateLimitExceededException if limit is exceeded
     */
    public void checkRateLimit(String key, int limit) {
        String redisKey = RATE_LIMIT_PREFIX + key;
        Long currentCount = redisTemplate.opsForValue().increment(redisKey);

        if (currentCount != null && currentCount == 1) {
            redisTemplate.expire(redisKey, WINDOW_DURATION);
        }

        if (currentCount != null && currentCount > limit) {
            log.warn("Rate limit exceeded for key: {} (count: {}/{})", key, currentCount, limit);
            throw new RateLimitExceededException(
                    "Rate limit exceeded. Maximum " + limit + " requests per minute. Try again later.");
        }
    }

    /**
     * Enforces the general API rate limit.
     */
    public void checkApiRateLimit(String clientIp) {
        checkRateLimit("api:" + clientIp, requestsPerMinute);
    }

    /**
     * Enforces the login-specific rate limit (stricter).
     */
    public void checkLoginRateLimit(String clientIp) {
        checkRateLimit("login:" + clientIp, loginAttemptsPerMinute);
    }
}
