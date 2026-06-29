package com.example.competitor.ai;

public record AiAnalysisResult(
        String rawResponse,
        String changeType,
        String mainMessage,
        String targetAudience,
        String offer,
        String cta,
        String positioningAngle,
        String salesRisk,
        String urgencyLevel
) {
}
