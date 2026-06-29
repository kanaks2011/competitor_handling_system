package com.example.competitor.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.firecrawl")
public record FirecrawlProperties(
        String apiKey,
        String baseUrl
) {
}
