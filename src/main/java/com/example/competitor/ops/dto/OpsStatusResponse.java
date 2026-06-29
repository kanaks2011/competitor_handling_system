package com.example.competitor.ops.dto;

import com.example.competitor.scheduler.dto.ScheduleConfigResponse;

import java.time.Instant;
import java.util.List;

public record OpsStatusResponse(
        Instant checkedAt,
        String overallStatus,
        PipelineMetrics pipeline,
        List<DependencyInfo> dependencies,
        ScheduleConfigResponse scheduler,
        CrawlLogSummary lastCrawl
) {
}
