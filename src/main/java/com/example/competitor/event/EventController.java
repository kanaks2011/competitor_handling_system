package com.example.competitor.event;

import com.example.competitor.event.dto.CompetitorEventDetailResponse;
import com.example.competitor.event.dto.CompetitorEventSummaryResponse;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/events")
@Validated
public class EventController {

    private final CompetitorEventService competitorEventService;

    public EventController(CompetitorEventService competitorEventService) {
        this.competitorEventService = competitorEventService;
    }

    @GetMapping("/competitors/{competitorId}")
    public Page<CompetitorEventSummaryResponse> listByCompetitor(
            @PathVariable @Min(1) Long competitorId,
            Pageable pageable
    ) {
        return competitorEventService.listByCompetitor(competitorId, pageable);
    }

    @GetMapping("/{id}")
    public CompetitorEventDetailResponse getEvent(@PathVariable @Min(1) Long id) {
        return competitorEventService.getEvent(id);
    }

    @GetMapping("/by-change/{detectedChangeId}")
    public CompetitorEventDetailResponse getByChange(@PathVariable @Min(1) Long detectedChangeId) {
        return competitorEventService.getByDetectedChange(detectedChangeId);
    }

    @PostMapping("/analyze/{detectedChangeId}")
    public CompetitorEventDetailResponse analyzeChange(@PathVariable @Min(1) Long detectedChangeId) {
        return competitorEventService.analyzeChange(detectedChangeId);
    }

    @PostMapping("/{eventId}/responses/regenerate")
    public CompetitorEventDetailResponse regenerateResponses(@PathVariable @Min(1) Long eventId) {
        return competitorEventService.regenerateResponses(eventId);
    }
}
