package com.example.competitor.competitor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateCompetitorRequest(
        @NotBlank @Size(max = 200) String name,
        @Size(max = 500) String websiteUrl,
        @Size(max = 2000) String description
) {
}
