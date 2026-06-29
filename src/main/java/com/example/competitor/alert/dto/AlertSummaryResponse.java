package com.example.competitor.alert.dto;

import com.example.competitor.alert.Alert;
import com.example.competitor.event.RiskLevel;

import java.time.Instant;

public record AlertSummaryResponse(
        Long id,
        Long competitorEventId,
        Long competitorId,
        String competitorName,
        RiskLevel urgencyLevel,
        String title,
        String summary,
        boolean emailSent,
        Instant emailSentAt,
        Instant readAt,
        Instant dismissedAt,
        Instant createdAt,
        boolean unread
) {
    public static AlertSummaryResponse from(Alert alert) {
        return new AlertSummaryResponse(
                alert.getId(),
                alert.getCompetitorEvent().getId(),
                alert.getCompetitor().getId(),
                alert.getCompetitor().getName(),
                alert.getUrgencyLevel(),
                alert.getTitle(),
                alert.getSummary(),
                alert.isEmailSent(),
                alert.getEmailSentAt(),
                alert.getReadAt(),
                alert.getDismissedAt(),
                alert.getCreatedAt(),
                alert.isUnread()
        );
    }
}
