package com.example.competitor.dashboard;

import com.example.competitor.dashboard.dto.CompetitorHealthResponse;
import com.example.competitor.dashboard.dto.CompetitorIntelligenceResponse;
import com.example.competitor.dashboard.dto.DashboardSummaryResponse;
import com.example.competitor.dashboard.dto.EventFeedItemResponse;
import com.example.competitor.event.RiskLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public DashboardSummaryResponse getSummary() {
        return dashboardService.getSummary();
    }

    @GetMapping("/feed")
    public Page<EventFeedItemResponse> getFeed(
            @RequestParam(required = false) Long competitorId,
            @RequestParam(required = false) RiskLevel urgencyLevel,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            Pageable pageable
    ) {
        return dashboardService.getFeed(competitorId, urgencyLevel, fromDate, toDate, pageable);
    }

    @GetMapping("/competitor-health")
    public List<CompetitorHealthResponse> getCompetitorHealth() {
        return dashboardService.getCompetitorHealth();
    }

    @GetMapping("/competitors/{competitorId}/intelligence")
    public CompetitorIntelligenceResponse getCompetitorIntelligence(@PathVariable Long competitorId) {
        return dashboardService.getCompetitorIntelligence(competitorId);
    }
}
