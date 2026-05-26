package com.project.urlshortener.url.service;

import com.project.urlshortener.cache.UrlCacheService;
import com.project.urlshortener.dto.url.ShortenRequest;
import com.project.urlshortener.dto.url.UrlResponse;
import com.project.urlshortener.entity.Url;
import com.project.urlshortener.entity.User;
import com.project.urlshortener.exception.DuplicateResourceException;
import com.project.urlshortener.exception.ResourceNotFoundException;
import com.project.urlshortener.exception.UrlExpiredException;
import com.project.urlshortener.kafka.ClickEvent;
import com.project.urlshortener.kafka.ClickEventProducer;
import com.project.urlshortener.repository.UrlRepository;
import com.project.urlshortener.repository.UserRepository;
import com.project.urlshortener.util.ShortCodeGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class UrlServiceImpl implements UrlService {

    private final UrlRepository urlRepository;
    private final UserRepository userRepository;
    private final UrlCacheService urlCacheService;
    private final ClickEventProducer clickEventProducer;

    @Override
    @Transactional
    public UrlResponse shortenUrl(ShortenRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String shortCode;

        // Use custom alias if provided, otherwise generate a unique code
        if (StringUtils.hasText(request.getCustomAlias())) {
            if (urlRepository.existsByShortCode(request.getCustomAlias())) {
                throw new DuplicateResourceException(
                        "Custom alias already taken: " + request.getCustomAlias());
            }
            shortCode = request.getCustomAlias();
        } else {
            shortCode = generateUniqueShortCode();
        }

        LocalDateTime expiryDate = null;
        if (request.getExpiryHours() != null && request.getExpiryHours() > 0) {
            expiryDate = LocalDateTime.now().plusHours(request.getExpiryHours());
        }

        Url url = Url.builder()
                .originalUrl(request.getOriginalUrl())
                .shortCode(shortCode)
                .customAlias(request.getCustomAlias())
                .expiryDate(expiryDate)
                .user(user)
                .build();

        urlRepository.save(url);

        // Pre-populate the Redis cache
        urlCacheService.cacheUrl(shortCode, request.getOriginalUrl());

        log.info("URL shortened: {} -> {}", shortCode, request.getOriginalUrl());

        return mapToResponse(url);
    }

    @Override
    public String resolveAndRedirect(String shortCode, String ipAddress, String userAgent) {
        // Step 1: Check Redis cache
        String cachedUrl = urlCacheService.getCachedUrl(shortCode);

        if (cachedUrl != null) {
            publishClickEvent(shortCode, ipAddress, userAgent);
            return cachedUrl;
        }

        // Step 2: Cache miss → query PostgreSQL
        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Short URL not found: " + shortCode));

        // Step 3: Check expiry
        if (url.getExpiryDate() != null && url.getExpiryDate().isBefore(LocalDateTime.now())) {
            urlCacheService.evictUrl(shortCode);
            throw new UrlExpiredException("This shortened URL has expired");
        }

        // Step 4: Populate cache for future requests
        urlCacheService.cacheUrl(shortCode, url.getOriginalUrl());

        // Step 5: Publish analytics event asynchronously via Kafka
        publishClickEvent(shortCode, ipAddress, userAgent);

        return url.getOriginalUrl();
    }

    @Override
    @Transactional
    public void deleteUrl(Long id, String userEmail) {
        Url url = urlRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("URL not found with ID: " + id));

        if (!url.getUser().getEmail().equals(userEmail)) {
            throw new ResourceNotFoundException("URL not found with ID: " + id);
        }

        urlCacheService.evictUrl(url.getShortCode());
        urlRepository.delete(url);

        log.info("URL deleted: {} (ID: {})", url.getShortCode(), id);
    }

    /**
     * Generates a unique short code with collision retry.
     * DSA: Retry with random generation until uniqueness is guaranteed.
     */
    private String generateUniqueShortCode() {
        String code;
        int maxRetries = 10;
        int attempt = 0;

        do {
            code = ShortCodeGenerator.generate();
            attempt++;
        } while (urlRepository.existsByShortCode(code) && attempt < maxRetries);

        if (attempt >= maxRetries) {
            // Extremely unlikely with 62^6 combinations
            throw new RuntimeException("Failed to generate unique short code after " + maxRetries + " attempts");
        }

        return code;
    }

    private void publishClickEvent(String shortCode, String ipAddress, String userAgent) {
        ClickEvent event = ClickEvent.builder()
                .shortCode(shortCode)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .timestamp(LocalDateTime.now().toString())
                .build();

        clickEventProducer.publishClickEvent(event);
    }

    private UrlResponse mapToResponse(Url url) {
        return UrlResponse.builder()
                .id(url.getId())
                .originalUrl(url.getOriginalUrl())
                .shortCode(url.getShortCode())
                .shortUrl("http://localhost:8080/" + url.getShortCode())
                .expiryDate(url.getExpiryDate())
                .clickCount(url.getClickCount())
                .createdAt(url.getCreatedAt())
                .build();
    }
}
