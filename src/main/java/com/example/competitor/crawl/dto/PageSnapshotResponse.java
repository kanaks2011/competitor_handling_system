package com.example.competitor.crawl.dto;

import com.example.competitor.crawl.PageSnapshot;
import com.example.competitor.crawl.SnapshotStatus;
import com.example.competitor.competitor.SourceType;

import java.time.Instant;

public record PageSnapshotResponse(
        Long id,
        Long competitorSourceId,
        SourceType sourceType,
        String sourceUrl,
        SnapshotStatus status,
        String errorMessage,
        int contentLength,
        Instant scrapedAt
) {
    public static PageSnapshotResponse from(PageSnapshot snapshot) {
        String content = snapshot.getContentText();
        return new PageSnapshotResponse(
                snapshot.getId(),
                snapshot.getCompetitorSource().getId(),
                snapshot.getCompetitorSource().getSourceType(),
                snapshot.getSourceUrl(),
                snapshot.getStatus(),
                snapshot.getErrorMessage(),
                content != null ? content.length() : 0,
                snapshot.getScrapedAt()
        );
    }
}
