package com.example.competitor.ops.dto;

import java.time.Instant;
import java.util.List;

public record OpsProbeResponse(
        Instant checkedAt,
        List<DependencyProbeResult> results
) {
}
