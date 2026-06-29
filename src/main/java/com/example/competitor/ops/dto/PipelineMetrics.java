package com.example.competitor.ops.dto;

public record PipelineMetrics(
        long significantChangesAwaitingAnalysis,
        long analysisPending,
        long analysisFailed,
        long responsesPending,
        long responsesFailed,
        long alertsEmailPending,
        long alertsEmailFailed,
        long weeklyReportsEmailFailed,
        boolean pipelineHealthy
) {
}
