package com.example.competitor.scheduler.dto;

import com.example.competitor.scheduler.ScheduleConfig;
import com.example.competitor.scheduler.ScheduleFrequency;

import java.time.Instant;

public record ScheduleConfigResponse(
        Long id,
        boolean enabled,
        ScheduleFrequency frequency,
        int runHour,
        int runMinute,
        Integer dayOfWeek,
        String timezone,
        Instant lastRunAt,
        Instant updatedAt,
        String cronDescription,
        Instant nextFireAt,
        boolean triggerRegistered
) {
    public static ScheduleConfigResponse from(ScheduleConfig config, Instant nextFireAt, boolean triggerRegistered) {
        return new ScheduleConfigResponse(
                config.getId(),
                config.isEnabled(),
                config.getFrequency(),
                config.getRunHour(),
                config.getRunMinute(),
                config.getDayOfWeek(),
                config.getTimezone(),
                config.getLastRunAt(),
                config.getUpdatedAt(),
                describeSchedule(config),
                nextFireAt,
                triggerRegistered
        );
    }

    private static String describeSchedule(ScheduleConfig config) {
        String time = String.format("%02d:%02d", config.getRunHour(), config.getRunMinute());
        return switch (config.getFrequency()) {
            case DAILY -> "Daily at " + time + " (" + config.getTimezone() + ")";
            case EVERY_2_DAYS -> "Every 2 days at " + time + " (" + config.getTimezone() + ")";
            case WEEKLY -> "Weekly on day " + config.getDayOfWeek() + " at " + time + " (" + config.getTimezone() + ")";
        };
    }
}
