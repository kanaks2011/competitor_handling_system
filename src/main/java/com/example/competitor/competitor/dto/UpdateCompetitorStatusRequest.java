package com.example.competitor.competitor.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateCompetitorStatusRequest(
        @NotNull Boolean active
) {
}
