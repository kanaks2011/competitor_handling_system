package com.example.competitor.event.dto;

import com.example.competitor.change.ChangeStatus;
import com.example.competitor.competitor.SourceType;
import com.example.competitor.event.AnalysisStatus;
import com.example.competitor.event.CompetitorEvent;
import com.example.competitor.event.RiskLevel;
import com.example.competitor.response.GeneratedResponse;
import com.example.competitor.response.dto.GeneratedResponseDto;

import java.time.Instant;

public record CompetitorEventDetailResponse(
        Long id,
        Long detectedChangeId,
        Long competitorId,
        String competitorName,
        Long competitorSourceId,
        SourceType sourceType,
        String sourceUrl,
        AnalysisStatus analysisStatus,
        String changeType,
        String mainMessage,
        String targetAudience,
        String offer,
        String cta,
        String positioningAngle,
        RiskLevel salesRisk,
        RiskLevel urgencyLevel,
        ChangeStatus changeStatus,
        String changeSummary,
        String diffUnified,
        String errorMessage,
        Instant detectedAt,
        Instant analyzedAt,
        Instant createdAt,
        GeneratedResponseDto generatedResponse
) {
    public static CompetitorEventDetailResponse from(CompetitorEvent event, GeneratedResponse generatedResponse) {
        var change = event.getDetectedChange();
        return new CompetitorEventDetailResponse(
                event.getId(),
                change.getId(),
                event.getCompetitor().getId(),
                event.getCompetitor().getName(),
                event.getCompetitorSource().getId(),
                event.getCompetitorSource().getSourceType(),
                change.getSourceUrl(),
                event.getAnalysisStatus(),
                event.getChangeType(),
                event.getMainMessage(),
                event.getTargetAudience(),
                event.getOffer(),
                event.getCta(),
                event.getPositioningAngle(),
                event.getSalesRisk(),
                event.getUrgencyLevel(),
                change.getChangeStatus(),
                change.getSummary(),
                change.getDiffUnified(),
                event.getErrorMessage(),
                change.getDetectedAt(),
                event.getAnalyzedAt(),
                event.getCreatedAt(),
                generatedResponse != null ? GeneratedResponseDto.from(generatedResponse) : null
        );
    }
}
