package com.example.competitor.competitor;

import com.example.competitor.competitor.dto.CompetitorDetailResponse;
import com.example.competitor.competitor.dto.CompetitorSummaryResponse;
import com.example.competitor.competitor.dto.CreateCompetitorRequest;
import com.example.competitor.competitor.dto.CreateSourceRequest;
import com.example.competitor.competitor.dto.SourceResponse;
import com.example.competitor.competitor.dto.UpdateCompetitorRequest;
import com.example.competitor.competitor.dto.UpdateCompetitorStatusRequest;
import com.example.competitor.competitor.dto.UpdateSourceRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/competitors")
public class CompetitorController {

    private final CompetitorService competitorService;

    public CompetitorController(CompetitorService competitorService) {
        this.competitorService = competitorService;
    }

    @GetMapping
    public List<CompetitorSummaryResponse> listCompetitors() {
        return competitorService.listCompetitors();
    }

    @GetMapping("/{id}")
    public CompetitorDetailResponse getCompetitor(@PathVariable Long id) {
        return competitorService.getCompetitor(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CompetitorDetailResponse createCompetitor(@Valid @RequestBody CreateCompetitorRequest request) {
        return competitorService.createCompetitor(request);
    }

    @PutMapping("/{id}")
    public CompetitorDetailResponse updateCompetitor(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCompetitorRequest request
    ) {
        return competitorService.updateCompetitor(id, request);
    }

    @PatchMapping("/{id}/status")
    public CompetitorDetailResponse updateCompetitorStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCompetitorStatusRequest request
    ) {
        return competitorService.updateCompetitorStatus(id, request.active());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCompetitor(@PathVariable Long id) {
        competitorService.deleteCompetitor(id);
    }

    @PostMapping("/{id}/sources")
    @ResponseStatus(HttpStatus.CREATED)
    public SourceResponse addSource(
            @PathVariable Long id,
            @Valid @RequestBody CreateSourceRequest request
    ) {
        return competitorService.addSource(id, request);
    }

    @PutMapping("/{competitorId}/sources/{sourceId}")
    public SourceResponse updateSource(
            @PathVariable Long competitorId,
            @PathVariable Long sourceId,
            @Valid @RequestBody UpdateSourceRequest request
    ) {
        return competitorService.updateSource(competitorId, sourceId, request);
    }

    @DeleteMapping("/{competitorId}/sources/{sourceId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSource(@PathVariable Long competitorId, @PathVariable Long sourceId) {
        competitorService.deleteSource(competitorId, sourceId);
    }
}
