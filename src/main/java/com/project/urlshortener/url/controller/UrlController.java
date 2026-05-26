package com.project.urlshortener.url.controller;

import com.project.urlshortener.dto.ApiResponse;
import com.project.urlshortener.dto.url.ShortenRequest;
import com.project.urlshortener.dto.url.UrlResponse;
import com.project.urlshortener.ratelimiter.RateLimiterService;
import com.project.urlshortener.url.service.UrlService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/url")
@RequiredArgsConstructor
@Tag(name = "URL Shortening", description = "URL shortening and management endpoints")
public class UrlController {

    private final UrlService urlService;
    private final RateLimiterService rateLimiterService;

    @PostMapping("/shorten")
    @Operation(summary = "Shorten a URL", description = "Creates a shortened URL with optional custom alias and expiry")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "URL shortened successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Custom alias already taken"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "429", description = "Rate limit exceeded"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Not authenticated")
    })
    public ResponseEntity<ApiResponse<UrlResponse>> shortenUrl(
            @Valid @RequestBody ShortenRequest request,
            Authentication authentication,
            HttpServletRequest httpRequest) {

        rateLimiterService.checkApiRateLimit(httpRequest.getRemoteAddr());

        String userEmail = authentication.getName();
        UrlResponse response = urlService.shortenUrl(request, userEmail);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "URL shortened successfully"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a shortened URL", description = "Deletes a shortened URL by its ID (owner only)")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "URL deleted successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "URL not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Not authenticated")
    })
    public ResponseEntity<ApiResponse<Void>> deleteUrl(
            @PathVariable Long id,
            Authentication authentication) {

        String userEmail = authentication.getName();
        urlService.deleteUrl(id, userEmail);

        return ResponseEntity.ok(ApiResponse.success(null, "URL deleted successfully"));
    }
}
