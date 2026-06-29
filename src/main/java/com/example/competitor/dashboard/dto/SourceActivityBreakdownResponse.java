package com.example.competitor.dashboard.dto;

import com.example.competitor.competitor.SourceType;
import com.example.competitor.event.RiskLevel;

import java.time.Instant;

public record SourceActivityBreakdownResponse(
        Long sourceId,
        SourceType sourceType,
        String sourceUrl,
        boolean active,
        long totalChanges,
        long significantChanges,
        Instant lastChangeAt
) {
}
