package com.example.competitor.ops.dto;

import com.example.competitor.scheduler.CrawlLogStatus;
import com.example.competitor.scheduler.CrawlTriggerType;

import java.time.Instant;

public record CrawlLogSummary(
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
}
