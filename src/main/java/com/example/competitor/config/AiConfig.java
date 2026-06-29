package com.example.competitor.config;

import com.example.competitor.ai.AiClient;
import com.example.competitor.gemini.GeminiClient;
import com.example.competitor.openai.OpenAiClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class AiConfig {

    private static final Logger log = LoggerFactory.getLogger(AiConfig.class);

    @Bean
    RestClient geminiRestClient(GeminiProperties properties) {
        return RestClient.builder()
                .baseUrl(properties.baseUrl())
                .defaultHeader("X-goog-api-key", properties.apiKey())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @Bean
    RestClient openAiRestClient(OpenAiProperties properties) {
        return RestClient.builder()
                .baseUrl(properties.baseUrl())
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + properties.apiKey())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @Bean
    GeminiClient geminiClient(RestClient geminiRestClient, GeminiProperties properties, JsonMapper jsonMapper) {
        return new GeminiClient(geminiRestClient, properties.model(), jsonMapper);
    }

    @Bean
    OpenAiClient openAiClient(RestClient openAiRestClient, OpenAiProperties properties, JsonMapper jsonMapper) {
        return new OpenAiClient(openAiRestClient, properties.model(), jsonMapper);
    }

    @Bean
    AiClient aiClient(
            AiProperties aiProperties,
            OpenAiClient openAiClient,
            GeminiClient geminiClient
    ) {
        if (aiProperties.useOpenAi()) {
            log.info("AI provider: OpenAI");
            return openAiClient;
        }
        log.info("AI provider: Gemini");
        return geminiClient;
    }
}
