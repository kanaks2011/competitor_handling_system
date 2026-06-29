package com.example.competitor.dashboard.dto;

import com.example.competitor.event.dto.CompetitorEventSummaryResponse;

import java.util.List;

public record CompetitorIntelligenceResponse(
        List<CompetitorEventSummaryResponse> recentEvents,
        List<SourceActivityBreakdownResponse> sourceBreakdown,
        List<TimelineItemResponse> timeline
) {
}
