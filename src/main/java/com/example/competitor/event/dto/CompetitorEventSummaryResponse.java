package com.example.competitor.event.dto;

import com.example.competitor.competitor.SourceType;
import com.example.competitor.event.AnalysisStatus;
import com.example.competitor.event.CompetitorEvent;
import com.example.competitor.event.RiskLevel;

import java.time.Instant;

public record CompetitorEventSummaryResponse(
        Long id,
        Long detectedChangeId,
        Long competitorId,
        SourceType sourceType,
        String sourceUrl,
        AnalysisStatus analysisStatus,
        String changeType,
        String mainMessage,
        RiskLevel salesRisk,
        RiskLevel urgencyLevel,
        Instant analyzedAt,
        Instant createdAt
) {
    public static CompetitorEventSummaryResponse from(CompetitorEvent event) {
        return new CompetitorEventSummaryResponse(
                event.getId(),
                event.getDetectedChange().getId(),
                event.getCompetitor().getId(),
                event.getCompetitorSource().getSourceType(),
                event.getCompetitorSource().getSourceUrl(),
                event.getAnalysisStatus(),
                event.getChangeType(),
                event.getMainMessage(),
                event.getSalesRisk(),
                event.getUrgencyLevel(),
                event.getAnalyzedAt(),
                event.getCreatedAt()
        );
    }
}
