package com.project.urlshortener.dto.url;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Response containing shortened URL details")
public class UrlResponse {

    @Schema(description = "URL record ID", example = "1")
    private Long id;

    @Schema(description = "Original long URL", example = "https://www.example.com/very/long/path")
    private String originalUrl;

    @Schema(description = "Generated short code", example = "aZ91x")
    private String shortCode;

    @Schema(description = "Full shortened URL", example = "http://localhost:8080/aZ91x")
    private String shortUrl;

    @Schema(description = "Expiry date (null if no expiry)")
    private LocalDateTime expiryDate;

    @Schema(description = "Total click count", example = "42")
    private Long clickCount;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;
}
