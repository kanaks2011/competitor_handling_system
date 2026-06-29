package com.example.competitor.scheduler.dto;

import com.example.competitor.scheduler.CrawlLog;
import com.example.competitor.scheduler.CrawlLogStatus;
import com.example.competitor.scheduler.CrawlTriggerType;

import java.time.Instant;

public record CrawlLogResponse(
        Long id,
        CrawlTriggerType triggerType,
        CrawlLogStatus status,
        Instant startedAt,
        Instant finishedAt,
        int competitorsTotal,
        int competitorsSuccess,
        int competitorsFailed,
        int competitorsSkipped,
        String errorMessage
) {
    public static CrawlLogResponse from(CrawlLog log) {
        return new CrawlLogResponse(
                log.getId(),
                log.getTriggerType(),
                log.getStatus(),
                log.getStartedAt(),
                log.getFinishedAt(),
                log.getCompetitorsTotal(),
                log.getCompetitorsSuccess(),
                log.getCompetitorsFailed(),
                log.getCompetitorsSkipped(),
                log.getErrorMessage()
        );
    }
}
