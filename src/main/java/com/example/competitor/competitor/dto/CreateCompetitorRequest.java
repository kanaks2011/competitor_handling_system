package com.example.competitor.competitor.dto;

import com.example.competitor.competitor.SourceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateCompetitorRequest(
        @NotBlank @Size(max = 200) String name,
        @Size(max = 500) String websiteUrl,
        @Size(max = 2000) String description,
        Boolean active
) {
}
