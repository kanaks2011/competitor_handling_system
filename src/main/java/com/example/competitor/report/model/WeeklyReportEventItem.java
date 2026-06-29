package com.example.competitor.report.model;

import com.example.competitor.event.RiskLevel;

import java.time.Instant;
import java.util.List;

public record WeeklyReportEventItem(
        Long eventId,
        String changeType,
        String mainMessage,
        RiskLevel urgencyLevel,
        RiskLevel salesRisk,
        String sourceType,
        String sourceUrl,
        Instant createdAt
) {
}
