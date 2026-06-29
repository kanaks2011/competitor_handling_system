package com.example.competitor.dashboard.dto;

import com.example.competitor.competitor.SourceType;
import com.example.competitor.event.AnalysisStatus;
import com.example.competitor.event.CompetitorEvent;
import com.example.competitor.event.RiskLevel;

import java.time.Instant;

public record EventFeedItemResponse(
        Long id,
        Long detectedChangeId,
        Long competitorId,
        String competitorName,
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
    public static EventFeedItemResponse from(CompetitorEvent event) {
        return new EventFeedItemResponse(
                event.getId(),
                event.getDetectedChange().getId(),
                event.getCompetitor().getId(),
                event.getCompetitor().getName(),
                event.getCompetitorSource().getSourceType(),
                event.getDetectedChange().getSourceUrl(),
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
