package com.example.competitor.competitor.dto;

import com.example.competitor.competitor.Competitor;

import com.example.competitor.crawl.CrawlJobStatus;

import java.time.Instant;

public record CompetitorSummaryResponse(
        Long id,
        String name,
        String websiteUrl,
        boolean active,
        int sourceCount,
        CrawlJobStatus lastCrawlStatus,
        Instant lastCrawledAt,
        Instant createdAt,
        Instant updatedAt
) {
    public static CompetitorSummaryResponse from(
            Competitor competitor,
            int sourceCount,
            CrawlJobStatus lastCrawlStatus,
            Instant lastCrawledAt
    ) {
        return new CompetitorSummaryResponse(
                competitor.getId(),
                competitor.getName(),
                competitor.getWebsiteUrl(),
                competitor.isActive(),
                sourceCount,
                lastCrawlStatus,
                lastCrawledAt,
                competitor.getCreatedAt(),
                competitor.getUpdatedAt()
        );
    }
}
