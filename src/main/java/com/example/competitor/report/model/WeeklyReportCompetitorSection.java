package com.example.competitor.report.model;

import com.example.competitor.event.RiskLevel;

import java.util.List;

public record WeeklyReportCompetitorSection(
        Long competitorId,
        String competitorName,
        RiskLevel highestUrgency,
        int eventCount,
        List<WeeklyReportEventItem> events
) {
}
