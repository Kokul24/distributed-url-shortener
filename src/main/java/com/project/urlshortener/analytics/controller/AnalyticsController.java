package com.project.urlshortener.analytics.controller;

import com.project.urlshortener.analytics.service.AnalyticsService;
import com.project.urlshortener.dto.ApiResponse;
import com.project.urlshortener.dto.analytics.AnalyticsResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "URL click analytics endpoints")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/{shortCode}")
    @Operation(summary = "Get URL analytics",
            description = "Returns click analytics for a shortened URL including timestamps, IPs, and user agents")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Analytics retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Short URL not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Not authenticated")
    })
    public ResponseEntity<ApiResponse<AnalyticsResponse>> getAnalytics(
            @PathVariable String shortCode) {

        AnalyticsResponse response = analyticsService.getAnalytics(shortCode);
        return ResponseEntity.ok(ApiResponse.success(response, "Analytics retrieved successfully"));
    }
}
