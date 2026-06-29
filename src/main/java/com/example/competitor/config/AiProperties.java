package com.example.competitor.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.ai")
public record AiProperties(
        String provider
) {
    public boolean useOpenAi() {
        return provider == null || provider.isBlank() || "openai".equalsIgnoreCase(provider);
    }
}
