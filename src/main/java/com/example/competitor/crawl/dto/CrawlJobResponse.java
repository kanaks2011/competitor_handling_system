package com.example.competitor.crawl.dto;

import com.example.competitor.crawl.CrawlJob;
import com.example.competitor.crawl.CrawlJobStatus;
import com.example.competitor.crawl.PageSnapshot;
import com.example.competitor.crawl.SnapshotStatus;

import java.time.Instant;
import java.util.List;

public record CrawlJobResponse(
        Long id,
        Long competitorId,
        CrawlJobStatus status,
        Instant startedAt,
        Instant finishedAt,
        String errorMessage,
        int sourcesTotal,
        int sourcesSuccess,
        int sourcesFailed,
        Instant createdAt,
        List<PageSnapshotResponse> snapshots
) {
    public static CrawlJobResponse from(CrawlJob job, List<PageSnapshot> snapshots) {
        return new CrawlJobResponse(
                job.getId(),
                job.getCompetitor().getId(),
                job.getStatus(),
                job.getStartedAt(),
                job.getFinishedAt(),
                job.getErrorMessage(),
                job.getSourcesTotal(),
                job.getSourcesSuccess(),
                job.getSourcesFailed(),
                job.getCreatedAt(),
                snapshots.stream().map(PageSnapshotResponse::from).toList()
        );
    }

    public static CrawlJobResponse summary(CrawlJob job) {
        return new CrawlJobResponse(
                job.getId(),
                job.getCompetitor().getId(),
                job.getStatus(),
                job.getStartedAt(),
                job.getFinishedAt(),
                job.getErrorMessage(),
                job.getSourcesTotal(),
                job.getSourcesSuccess(),
                job.getSourcesFailed(),
                job.getCreatedAt(),
                List.of()
        );
    }
}
