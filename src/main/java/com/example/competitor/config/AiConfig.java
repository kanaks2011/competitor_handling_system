package com.example.competitor.config;

import com.example.competitor.ai.AiClient;
import com.example.competitor.openai.OpenAiClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ai.chat.client.ChatClient;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class AiConfig {

    private static final Logger log = LoggerFactory.getLogger(AiConfig.class);

    @Bean
    OpenAiClient openAiClient(ChatClient.Builder chatClientBuilder, JsonMapper jsonMapper) {
        return new OpenAiClient(chatClientBuilder, jsonMapper);
    }

    @Bean
    AiClient aiClient(OpenAiClient openAiClient) {
        log.info("AI provider: OpenAI");
        return openAiClient;
    }
}
