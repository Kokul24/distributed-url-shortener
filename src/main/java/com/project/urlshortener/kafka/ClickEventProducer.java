package com.project.urlshortener.kafka;

import com.project.urlshortener.config.KafkaConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/**
 * Publishes click analytics events to Kafka.
 *
 * The producer fires-and-forgets to keep the redirect path
 * as fast as possible. Analytics are processed asynchronously
 * by the consumer, decoupling write latency from user experience.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ClickEventProducer {

    private final KafkaTemplate<String, ClickEvent> kafkaTemplate;

    public void publishClickEvent(ClickEvent event) {
        kafkaTemplate.send(KafkaConfig.CLICK_EVENTS_TOPIC, event.getShortCode(), event);
        log.info("Published click event for shortCode: {}", event.getShortCode());
    }
}
