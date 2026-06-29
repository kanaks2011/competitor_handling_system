package com.example.competitor.dashboard.dto;

public record DashboardSummaryResponse(
        long totalCompetitors,
        long activeCompetitors,
        long eventsThisWeek,
        long unreadAlerts
) {
}
