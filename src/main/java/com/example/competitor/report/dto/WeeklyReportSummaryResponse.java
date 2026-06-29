package com.example.competitor.report.dto;

import com.example.competitor.report.WeeklyReport;
import com.example.competitor.report.WeeklyReportStatus;

import java.time.Instant;

public record WeeklyReportSummaryResponse(
        Long id,
        String title,
        Instant periodStart,
        Instant periodEnd,
        int eventCount,
        int highUrgencyCount,
        int competitorCount,
        boolean emailSent,
        Instant emailSentAt,
        String emailError,
        WeeklyReportStatus status,
        Instant createdAt
) {
    public static WeeklyReportSummaryResponse from(WeeklyReport report) {
        return new WeeklyReportSummaryResponse(
                report.getId(),
                report.getTitle(),
                report.getPeriodStart(),
                report.getPeriodEnd(),
                report.getEventCount(),
                report.getHighUrgencyCount(),
                report.getCompetitorCount(),
                report.isEmailSent(),
                report.getEmailSentAt(),
                report.getEmailError(),
                report.getStatus(),
                report.getCreatedAt()
        );
    }
}
