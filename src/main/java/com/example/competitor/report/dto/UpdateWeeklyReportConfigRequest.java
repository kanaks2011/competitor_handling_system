package com.example.competitor.report.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateWeeklyReportConfigRequest(
        @NotNull Boolean enabled,
        @Min(1) @Max(7) int dayOfWeek,
        @Min(0) @Max(23) int runHour,
        @Min(0) @Max(59) int runMinute,
        @NotBlank String timezone
) {
}
