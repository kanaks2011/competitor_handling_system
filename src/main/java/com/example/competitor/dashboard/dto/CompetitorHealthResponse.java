package com.example.competitor.dashboard.dto;

import com.example.competitor.event.RiskLevel;

import java.time.Instant;

public record CompetitorHealthResponse(
        Long competitorId,
        String competitorName,
        boolean active,
        int totalSources,
        int activeSources,
        long eventsThisWeek,
        long significantChangesThisWeek,
        RiskLevel highestUrgencyThisWeek,
        Instant lastEventAt,
        Instant lastChangeAt,
        HealthStatus healthStatus
) {
    public enum HealthStatus {
        CRITICAL,
        WATCH,
        STABLE,
        INACTIVE
    }
}
