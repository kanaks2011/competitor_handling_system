package com.example.competitor.notification.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateNotificationRecipientRequest(
        @NotBlank @Email @Size(max = 255) String email,
        @Size(max = 200) String name,
        Boolean alertEnabled,
        Boolean weeklyReportEnabled
) {
}
