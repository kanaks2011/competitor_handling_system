package com.example.competitor.competitor.dto;

import com.example.competitor.competitor.Competitor;
import com.example.competitor.competitor.CompetitorSource;
import com.example.competitor.competitor.SourceType;

import java.time.Instant;
import java.util.List;

public record SourceResponse(
        Long id,
        SourceType sourceType,
        String sourceUrl,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
    public static SourceResponse from(CompetitorSource source) {
        return new SourceResponse(
                source.getId(),
                source.getSourceType(),
                source.getSourceUrl(),
                source.isActive(),
                source.getCreatedAt(),
                source.getUpdatedAt()
        );
    }
}
