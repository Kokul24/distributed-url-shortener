package com.project.urlshortener.dto.url;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.validator.constraints.URL;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request body for shortening a URL")
public class ShortenRequest {

    @NotBlank(message = "Original URL is required")
    @URL(message = "Invalid URL format")
    @Schema(description = "The original long URL to shorten", example = "https://www.example.com/very/long/path/to/resource?param=value")
    private String originalUrl;

    @Size(max = 30, message = "Custom alias must be at most 30 characters")
    @Schema(description = "Optional custom alias (leave blank for auto-generated)", example = "my-custom-link")
    private String customAlias;

    @Schema(description = "Optional expiry duration in hours (null = never expires)", example = "24")
    private Integer expiryHours;
}
