package com.example.competitor.change;

import com.example.competitor.change.dto.DetectedChangeDetailResponse;
import com.example.competitor.change.dto.DetectedChangeSummaryResponse;
import com.example.competitor.competitor.SourceType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/changes")
public class ChangeController {

    private final DetectedChangeService detectedChangeService;

    public ChangeController(DetectedChangeService detectedChangeService) {
        this.detectedChangeService = detectedChangeService;
    }

    @GetMapping("/competitors/{competitorId}")
    public Page<DetectedChangeSummaryResponse> listByCompetitor(
            @PathVariable Long competitorId,
            @RequestParam(required = false) SourceType sourceType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = "false") boolean significantOnly,
            @RequestParam(defaultValue = "false") boolean includeNoChange,
            Pageable pageable
    ) {
        return detectedChangeService.listChanges(
                competitorId,
                sourceType,
                fromDate,
                toDate,
                significantOnly,
                includeNoChange,
                pageable
        );
    }

    @GetMapping("/{id}")
    public DetectedChangeDetailResponse getChange(@PathVariable Long id) {
        return detectedChangeService.getChange(id);
    }
}
