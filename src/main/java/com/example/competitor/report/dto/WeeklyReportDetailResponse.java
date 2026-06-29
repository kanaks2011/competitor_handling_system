package com.example.competitor.report.dto;

import com.example.competitor.report.WeeklyReport;
import com.example.competitor.report.WeeklyReportStatus;

import java.time.Instant;

public record WeeklyReportDetailResponse(
        Long id,
        String title,
        Instant periodStart,
        Instant periodEnd,
        String htmlContent,
        int eventCount,
        int highUrgencyCount,
        int competitorCount,
        boolean emailSent,
        Instant emailSentAt,
        String emailError,
        WeeklyReportStatus status,
        Instant createdAt
) {
    public static WeeklyReportDetailResponse from(WeeklyReport report) {
        return new WeeklyReportDetailResponse(
                report.getId(),
                report.getTitle(),
                report.getPeriodStart(),
                report.getPeriodEnd(),
                report.getHtmlContent(),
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
