package com.example.competitor.dashboard.dto;

import com.example.competitor.change.ChangeStatus;
import com.example.competitor.competitor.SourceType;
import com.example.competitor.event.RiskLevel;

import java.time.Instant;

public record TimelineItemResponse(
        Long changeId,
        Long eventId,
        SourceType sourceType,
        String sourceUrl,
        ChangeStatus changeStatus,
        String summary,
        RiskLevel urgencyLevel,
        Instant detectedAt
) {
}
