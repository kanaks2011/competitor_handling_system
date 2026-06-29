package com.example.competitor.change;

import com.example.competitor.change.dto.DetectedChangeDetailResponse;
import com.example.competitor.change.dto.DetectedChangeSummaryResponse;
import com.example.competitor.competitor.CompetitorRepository;
import com.example.competitor.competitor.SourceType;
import com.example.competitor.event.CompetitorEvent;
import com.example.competitor.event.CompetitorEventRepository;
import com.example.competitor.exception.NotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DetectedChangeService {

    private final DetectedChangeRepository detectedChangeRepository;
    private final CompetitorRepository competitorRepository;
    private final CompetitorEventRepository competitorEventRepository;

    public DetectedChangeService(
            DetectedChangeRepository detectedChangeRepository,
            CompetitorRepository competitorRepository,
            CompetitorEventRepository competitorEventRepository
    ) {
        this.detectedChangeRepository = detectedChangeRepository;
        this.competitorRepository = competitorRepository;
        this.competitorEventRepository = competitorEventRepository;
    }

    @Transactional(readOnly = true)
    public Page<DetectedChangeSummaryResponse> listChanges(
            Long competitorId,
            SourceType sourceType,
            LocalDate fromDate,
            LocalDate toDate,
            boolean significantOnly,
            boolean includeNoChange,
            Pageable pageable
    ) {
        if (!competitorRepository.existsById(competitorId)) {
            throw new NotFoundException("Competitor not found");
        }

        Instant fromInstant = fromDate != null ? fromDate.atStartOfDay(ZoneOffset.UTC).toInstant() : null;
        Instant toInstant = toDate != null ? toDate.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant() : null;

        Page<DetectedChange> changes = detectedChangeRepository.findAll(
                DetectedChangeSpecifications.withFilters(
                        competitorId,
                        sourceType,
                        fromInstant,
                        toInstant,
                        significantOnly,
                        includeNoChange
                ),
                pageable
        );

        List<Long> changeIds = changes.getContent().stream().map(DetectedChange::getId).toList();
        Map<Long, CompetitorEvent> eventsByChangeId = competitorEventRepository.findByDetectedChangeIdIn(changeIds)
                .stream()
                .collect(Collectors.toMap(event -> event.getDetectedChange().getId(), Function.identity()));

        return changes.map(change -> DetectedChangeSummaryResponse.from(
                change,
                eventsByChangeId.get(change.getId())
        ));
    }

    @Transactional(readOnly = true)
    public DetectedChangeDetailResponse getChange(Long id) {
        DetectedChange change = detectedChangeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Detected change not found"));
        change.getCompetitor().getId();
        return DetectedChangeDetailResponse.from(change);
    }
}
