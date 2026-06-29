package com.example.competitor.report.model;

import java.util.List;

public record WeeklyReportViewModel(
        String title,
        String periodLabel,
        String generatedAtLabel,
        String frontendBaseUrl,
        int totalEvents,
        int highUrgencyEvents,
        int competitorCount,
        List<WeeklyReportCompetitorSection> competitorSections
) {
}
