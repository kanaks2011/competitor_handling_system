package com.example.competitor.ops.dto;

public record DependencyProbeResult(
        String name,
        boolean reachable,
        String message,
        long durationMs
) {
}
