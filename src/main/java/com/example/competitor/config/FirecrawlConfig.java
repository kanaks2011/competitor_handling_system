package com.example.competitor.config;

import com.example.competitor.crawl.FirecrawlClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

@Configuration
public class FirecrawlConfig {

    @Bean
    RestClient firecrawlRestClient(FirecrawlProperties properties) {
        return RestClient.builder()
                .baseUrl(properties.baseUrl())
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + properties.apiKey())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @Bean
    FirecrawlClient firecrawlClient(RestClient firecrawlRestClient) {
        return new FirecrawlClient(firecrawlRestClient);
    }
}
