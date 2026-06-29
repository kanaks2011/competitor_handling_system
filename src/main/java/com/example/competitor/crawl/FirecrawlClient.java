package com.example.competitor.crawl;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

public class FirecrawlClient {

    private final RestClient restClient;

    public FirecrawlClient(RestClient firecrawlRestClient) {
        this.restClient = firecrawlRestClient;
    }

    public FirecrawlScrapeResult scrape(String url) {
        FirecrawlScrapeResponse response = restClient.post()
                .uri("/scrape")
                .body(Map.of(
                        "url", url,
                        "formats", List.of("markdown"),
                        "onlyMainContent", true
                ))
                .retrieve()
                .onStatus(HttpStatusCode::isError, (req, res) -> {
                    throw new FirecrawlException("Firecrawl request failed with status " + res.getStatusCode());
                })
                .body(FirecrawlScrapeResponse.class);

        if (response == null) {
            throw new FirecrawlException("Empty response from Firecrawl");
        }

        if (!response.success()) {
            throw new FirecrawlException(response.error() != null ? response.error() : "Firecrawl scrape failed");
        }

        if (response.data() == null) {
            throw new FirecrawlException("Firecrawl returned no page data");
        }

        String markdown = response.data().markdown();
        if (markdown == null || markdown.isBlank()) {
            throw new FirecrawlException("Firecrawl returned empty page content");
        }

        return new FirecrawlScrapeResult(markdown.trim());
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record FirecrawlScrapeResponse(
            boolean success,
            String error,
            FirecrawlScrapeData data
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record FirecrawlScrapeData(
            String markdown,
            String html
    ) {
    }

    public record FirecrawlScrapeResult(String markdown) {
    }

    public static class FirecrawlException extends RuntimeException {
        public FirecrawlException(String message) {
            super(message);
        }
    }
}
