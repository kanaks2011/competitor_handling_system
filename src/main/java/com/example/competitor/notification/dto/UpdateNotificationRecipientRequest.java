package com.example.competitor.notification.dto;

import jakarta.validation.constraints.Size;

public record UpdateNotificationRecipientRequest(
        @Size(max = 200) String name,
        Boolean alertEnabled,
        Boolean weeklyReportEnabled,
        Boolean active
) {
}
