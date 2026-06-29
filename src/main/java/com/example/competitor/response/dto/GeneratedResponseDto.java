package com.example.competitor.response.dto;

import com.example.competitor.event.AnalysisStatus;
import com.example.competitor.response.GeneratedResponse;

import java.time.Instant;

public record GeneratedResponseDto(
        Long id,
        Long competitorEventId,
        AnalysisStatus status,
        String counterPositioning,
        String battlecardUpdate,
        String campaignIdea,
        String socialPostIdea,
        String emailAngle,
        String objectionHandlingNote,
        String errorMessage,
        Instant generatedAt
) {
    public static GeneratedResponseDto from(GeneratedResponse response) {
        return new GeneratedResponseDto(
                response.getId(),
                response.getCompetitorEvent().getId(),
                response.getStatus(),
                response.getCounterPositioning(),
                response.getBattlecardUpdate(),
                response.getCampaignIdea(),
                response.getSocialPostIdea(),
                response.getEmailAngle(),
                response.getObjectionHandlingNote(),
                response.getErrorMessage(),
                response.getGeneratedAt()
        );
    }
}
