package com.project.urlshortener.analytics.service;

import com.project.urlshortener.dto.analytics.AnalyticsResponse;

public interface AnalyticsService {

    AnalyticsResponse getAnalytics(String shortCode);
}
