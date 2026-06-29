package com.example.competitor.change.dto;

import com.example.competitor.change.ChangeStatus;
import com.example.competitor.change.DetectedChange;
import com.example.competitor.change.SignificanceLevel;
import com.example.competitor.competitor.SourceType;
import com.example.competitor.event.AnalysisStatus;
import com.example.competitor.event.CompetitorEvent;

import java.time.Instant;

public record DetectedChangeSummaryResponse(
        Long id,
        SourceType sourceType,
        String sourceUrl,
        ChangeStatus changeStatus,
        SignificanceLevel significanceLevel,
        int significanceScore,
        boolean significant,
        int linesAdded,
        int linesRemoved,
        String summary,
        Instant detectedAt,
        Long eventId,
        AnalysisStatus analysisStatus
) {
    public static DetectedChangeSummaryResponse from(DetectedChange change, CompetitorEvent event) {
        return new DetectedChangeSummaryResponse(
                change.getId(),
                change.getSourceType(),
                change.getSourceUrl(),
                change.getChangeStatus(),
                change.getSignificanceLevel(),
                change.getSignificanceScore(),
                change.isSignificant(),
                change.getLinesAdded(),
                change.getLinesRemoved(),
                change.getSummary(),
                change.getDetectedAt(),
                event != null ? event.getId() : null,
                event != null ? event.getAnalysisStatus() : null
        );
    }
}
