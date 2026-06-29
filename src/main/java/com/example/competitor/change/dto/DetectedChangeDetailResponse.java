package com.example.competitor.change.dto;

import com.example.competitor.change.ChangeStatus;
import com.example.competitor.change.DetectedChange;
import com.example.competitor.change.SignificanceLevel;
import com.example.competitor.competitor.SourceType;

import java.time.Instant;

public record DetectedChangeDetailResponse(
        Long id,
        Long competitorId,
        Long competitorSourceId,
        Long currentSnapshotId,
        Long previousSnapshotId,
        SourceType sourceType,
        String sourceUrl,
        ChangeStatus changeStatus,
        SignificanceLevel significanceLevel,
        int significanceScore,
        boolean significant,
        int linesAdded,
        int linesRemoved,
        String summary,
        String diffUnified,
        String diffHtml,
        Instant detectedAt
) {
    public static DetectedChangeDetailResponse from(DetectedChange change) {
        return new DetectedChangeDetailResponse(
                change.getId(),
                change.getCompetitor().getId(),
                change.getCompetitorSource().getId(),
                change.getCurrentSnapshot().getId(),
                change.getPreviousSnapshot() != null ? change.getPreviousSnapshot().getId() : null,
                change.getSourceType(),
                change.getSourceUrl(),
                change.getChangeStatus(),
                change.getSignificanceLevel(),
                change.getSignificanceScore(),
                change.isSignificant(),
                change.getLinesAdded(),
                change.getLinesRemoved(),
                change.getSummary(),
                change.getDiffUnified(),
                change.getDiffHtml(),
                change.getDetectedAt()
        );
    }
}
