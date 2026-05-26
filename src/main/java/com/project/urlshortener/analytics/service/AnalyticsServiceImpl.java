package com.project.urlshortener.analytics.service;

import com.project.urlshortener.dto.analytics.AnalyticsResponse;
import com.project.urlshortener.entity.ClickAnalytics;
import com.project.urlshortener.entity.Url;
import com.project.urlshortener.exception.ResourceNotFoundException;
import com.project.urlshortener.repository.AnalyticsRepository;
import com.project.urlshortener.repository.UrlRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsServiceImpl implements AnalyticsService {

    private final AnalyticsRepository analyticsRepository;
    private final UrlRepository urlRepository;

    @Override
    @Transactional(readOnly = true)
    public AnalyticsResponse getAnalytics(String shortCode) {
        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "URL not found for shortCode: " + shortCode));

        List<ClickAnalytics> clicks = analyticsRepository.findByUrlOrderByTimestampDesc(url);

        List<AnalyticsResponse.ClickDetail> clickDetails = clicks.stream()
                .map(click -> AnalyticsResponse.ClickDetail.builder()
                        .timestamp(click.getTimestamp().toString())
                        .ipAddress(click.getIpAddress())
                        .userAgent(click.getUserAgent())
                        .country(click.getCountry())
                        .build())
                .toList();

        log.info("Analytics retrieved for shortCode: {} ({} clicks)", shortCode, clicks.size());

        return AnalyticsResponse.builder()
                .shortCode(shortCode)
                .originalUrl(url.getOriginalUrl())
                .totalClicks(url.getClickCount())
                .clicks(clickDetails)
                .build();
    }
}
