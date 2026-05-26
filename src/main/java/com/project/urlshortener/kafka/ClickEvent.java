package com.project.urlshortener.kafka;

import lombok.*;

import java.io.Serializable;

/**
 * Kafka event payload for click analytics.
 * Published by the redirect endpoint and consumed asynchronously
 * by the analytics consumer to decouple write-heavy analytics
 * from the low-latency redirect path.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClickEvent implements Serializable {

    private String shortCode;
    private String ipAddress;
    private String userAgent;
    private String timestamp;
}
