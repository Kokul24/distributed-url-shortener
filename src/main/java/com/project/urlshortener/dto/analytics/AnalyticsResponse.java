package com.project.urlshortener.dto.analytics;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Analytics data for a shortened URL")
public class AnalyticsResponse {

    @Schema(description = "Short code", example = "aZ91x")
    private String shortCode;

    @Schema(description = "Original URL", example = "https://www.example.com")
    private String originalUrl;

    @Schema(description = "Total click count", example = "150")
    private Long totalClicks;

    @Schema(description = "Individual click event details")
    private List<ClickDetail> clicks;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Individual click event detail")
    public static class ClickDetail {

        @Schema(description = "Click timestamp")
        private String timestamp;

        @Schema(description = "Client IP address", example = "192.168.1.1")
        private String ipAddress;

        @Schema(description = "Client user agent string")
        private String userAgent;

        @Schema(description = "Country of origin", example = "US")
        private String country;
    }
}
