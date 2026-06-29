package com.example.competitor.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({
        JwtProperties.class,
        CorsProperties.class,
        FirecrawlProperties.class,
        GeminiProperties.class,
        AiProperties.class,
        OpenAiProperties.class,
        MailProperties.class,
        RateLimitProperties.class
})
public class AppConfig {
}
