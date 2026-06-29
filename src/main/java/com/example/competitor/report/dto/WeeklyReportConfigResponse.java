package com.example.competitor.report.dto;

import com.example.competitor.report.WeeklyReportConfig;

import java.time.DayOfWeek;
import java.time.Instant;

public record WeeklyReportConfigResponse(
        Long id,
        boolean enabled,
        int dayOfWeek,
        int runHour,
        int runMinute,
        String timezone,
        Instant updatedAt,
        String scheduleDescription,
        Instant nextFireAt,
        boolean triggerRegistered
) {
    public static WeeklyReportConfigResponse from(
            WeeklyReportConfig config,
            Instant nextFireAt,
            boolean triggerRegistered
    ) {
        return new WeeklyReportConfigResponse(
                config.getId(),
                config.isEnabled(),
                config.getDayOfWeek(),
                config.getRunHour(),
                config.getRunMinute(),
                config.getTimezone(),
                config.getUpdatedAt(),
                describeSchedule(config),
                nextFireAt,
                triggerRegistered
        );
    }

    private static String describeSchedule(WeeklyReportConfig config) {
        String time = String.format("%02d:%02d", config.getRunHour(), config.getRunMinute());
        DayOfWeek dayOfWeek = DayOfWeek.of(config.getDayOfWeek());
        String day = dayOfWeek.name().charAt(0) + dayOfWeek.name().substring(1).toLowerCase();
        return "Weekly on " + day + " at " + time + " (" + config.getTimezone() + ")";
    }
}
