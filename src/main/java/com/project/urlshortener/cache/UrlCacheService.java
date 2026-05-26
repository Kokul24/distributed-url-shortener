package com.project.urlshortener.cache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * Redis-backed URL cache service.
 *
 * Implements the cache-aside pattern:
 * 1. Check cache on read
 * 2. On miss → fetch from DB → populate cache
 * 3. On write → invalidate cache
 *
 * This decouples the hot redirect path from PostgreSQL,
 * enabling sub-millisecond lookups for frequently accessed URLs.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UrlCacheService {

    private static final String CACHE_PREFIX = "url:";
    private static final Duration DEFAULT_TTL = Duration.ofHours(24);

    private final RedisTemplate<String, String> redisTemplate;

    /**
     * Retrieves the original URL from cache.
     *
     * @param shortCode the short code key
     * @return original URL or null if not cached
     */
    public String getCachedUrl(String shortCode) {
        String url = redisTemplate.opsForValue().get(CACHE_PREFIX + shortCode);
        if (url != null) {
            log.debug("Cache HIT for shortCode: {}", shortCode);
        } else {
            log.debug("Cache MISS for shortCode: {}", shortCode);
        }
        return url;
    }

    /**
     * Caches a short code → original URL mapping.
     *
     * @param shortCode  the short code key
     * @param originalUrl the original URL value
     */
    public void cacheUrl(String shortCode, String originalUrl) {
        redisTemplate.opsForValue().set(CACHE_PREFIX + shortCode, originalUrl, DEFAULT_TTL);
        log.debug("Cached URL for shortCode: {}", shortCode);
    }

    /**
     * Removes a cached URL entry (e.g., on deletion or expiry).
     *
     * @param shortCode the short code to evict
     */
    public void evictUrl(String shortCode) {
        redisTemplate.delete(CACHE_PREFIX + shortCode);
        log.debug("Evicted cache for shortCode: {}", shortCode);
    }
}
