package com.example.competitor.ai;

public record AiResponseGenerationResult(
        String rawResponse,
        String counterPositioning,
        String battlecardUpdate,
        String campaignIdea,
        String socialPostIdea,
        String emailAngle,
        String objectionHandlingNote
) {
}
