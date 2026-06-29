package com.example.competitor.scheduler.dto;

import com.example.competitor.scheduler.ScheduleConfig;
import com.example.competitor.scheduler.ScheduleFrequency;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateScheduleConfigRequest(
        @NotNull Boolean enabled,
        @NotNull ScheduleFrequency frequency,
        @Min(0) @Max(23) int runHour,
        @Min(0) @Max(59) int runMinute,
        @Min(1) @Max(7) Integer dayOfWeek,
        @NotBlank String timezone
) {
}
