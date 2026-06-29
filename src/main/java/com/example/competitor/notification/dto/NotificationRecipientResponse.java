package com.example.competitor.notification.dto;

import com.example.competitor.notification.NotificationRecipient;

import java.time.Instant;

public record NotificationRecipientResponse(
        Long id,
        String email,
        String name,
        boolean alertEnabled,
        boolean weeklyReportEnabled,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
    public static NotificationRecipientResponse from(NotificationRecipient recipient) {
        return new NotificationRecipientResponse(
                recipient.getId(),
                recipient.getEmail(),
                recipient.getName(),
                recipient.isAlertEnabled(),
                recipient.isWeeklyReportEnabled(),
                recipient.isActive(),
                recipient.getCreatedAt(),
                recipient.getUpdatedAt()
        );
    }
}
