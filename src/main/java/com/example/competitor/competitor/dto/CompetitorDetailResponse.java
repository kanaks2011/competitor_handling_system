package com.example.competitor.competitor.dto;

import com.example.competitor.competitor.Competitor;

import java.time.Instant;
import java.util.List;

public record CompetitorDetailResponse(
        Long id,
        String name,
        String websiteUrl,
        String description,
        boolean active,
        List<SourceResponse> sources,
        Instant createdAt,
        Instant updatedAt
) {
    public static CompetitorDetailResponse from(Competitor competitor) {
        return new CompetitorDetailResponse(
                competitor.getId(),
                competitor.getName(),
                competitor.getWebsiteUrl(),
                competitor.getDescription(),
                competitor.isActive(),
                competitor.getSources().stream().map(SourceResponse::from).toList(),
                competitor.getCreatedAt(),
                competitor.getUpdatedAt()
        );
    }
}
