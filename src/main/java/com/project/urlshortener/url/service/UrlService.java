package com.project.urlshortener.url.service;

import com.project.urlshortener.dto.url.ShortenRequest;
import com.project.urlshortener.dto.url.UrlResponse;

public interface UrlService {

    UrlResponse shortenUrl(ShortenRequest request, String userEmail);

    String resolveAndRedirect(String shortCode, String ipAddress, String userAgent);

    void deleteUrl(Long id, String userEmail);
}
