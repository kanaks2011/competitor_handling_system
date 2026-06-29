package com.example.competitor.competitor.dto;

import com.example.competitor.competitor.SourceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateSourceRequest(
        @NotNull SourceType sourceType,
        @NotBlank @Size(max = 1000) String sourceUrl,
        Boolean active
) {
}
