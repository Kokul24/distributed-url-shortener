package com.project.urlshortener.kafka;

import com.project.urlshortener.config.KafkaConfig;
import com.project.urlshortener.entity.ClickAnalytics;
import com.project.urlshortener.entity.Url;
import com.project.urlshortener.repository.AnalyticsRepository;
import com.project.urlshortener.repository.UrlRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Consumes click events from Kafka and persists analytics records.
 *
 * This consumer runs asynchronously from the redirect path,
 * ensuring that analytics storage doesn't impact redirect latency.
 * Multiple consumer instances can process events in parallel
 * thanks to Kafka's partitioning model.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ClickEventConsumer {

    private final AnalyticsRepository analyticsRepository;
    private final UrlRepository urlRepository;

    @KafkaListener(
            topics = KafkaConfig.CLICK_EVENTS_TOPIC,
            groupId = "analytics-consumer-group",
            properties = {
                    "spring.json.type.mapping=com.project.urlshortener.kafka.ClickEvent:com.project.urlshortener.kafka.ClickEvent"
            }
    )
    @Transactional
    public void consumeClickEvent(ClickEvent event) {
        log.info("Consumed click event for shortCode: {}", event.getShortCode());

        Optional<Url> urlOpt = urlRepository.findByShortCode(event.getShortCode());

        if (urlOpt.isEmpty()) {
            log.warn("URL not found for shortCode: {}. Skipping analytics.", event.getShortCode());
            return;
        }

        Url url = urlOpt.get();

        ClickAnalytics analytics = ClickAnalytics.builder()
                .url(url)
                .timestamp(LocalDateTime.parse(event.getTimestamp()))
                .ipAddress(event.getIpAddress())
                .userAgent(event.getUserAgent())
                .country("Unknown") // GeoIP integration point
                .build();

        analyticsRepository.save(analytics);

        // Increment click count atomically in the database
        urlRepository.incrementClickCount(event.getShortCode());

        log.info("Stored analytics for shortCode: {}", event.getShortCode());
    }
}
