package com.example.competitor.dashboard;

import com.example.competitor.alert.AlertRepository;
import com.example.competitor.change.ChangeStatus;
import com.example.competitor.change.DetectedChange;
import com.example.competitor.change.DetectedChangeRepository;
import com.example.competitor.competitor.Competitor;
import com.example.competitor.competitor.CompetitorRepository;
import com.example.competitor.competitor.CompetitorSource;
import com.example.competitor.dashboard.dto.CompetitorHealthResponse;
import com.example.competitor.dashboard.dto.CompetitorIntelligenceResponse;
import com.example.competitor.dashboard.dto.DashboardSummaryResponse;
import com.example.competitor.dashboard.dto.EventFeedItemResponse;
import com.example.competitor.dashboard.dto.SourceActivityBreakdownResponse;
import com.example.competitor.dashboard.dto.TimelineItemResponse;
import com.example.competitor.event.CompetitorEvent;
import com.example.competitor.event.CompetitorEventRepository;
import com.example.competitor.event.RiskLevel;
import com.example.competitor.event.dto.CompetitorEventSummaryResponse;
import com.example.competitor.exception.NotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final CompetitorRepository competitorRepository;
    private final CompetitorEventRepository competitorEventRepository;
    private final DetectedChangeRepository detectedChangeRepository;
    private final AlertRepository alertRepository;

    public DashboardService(
            CompetitorRepository competitorRepository,
            CompetitorEventRepository competitorEventRepository,
            DetectedChangeRepository detectedChangeRepository,
            AlertRepository alertRepository
    ) {
        this.competitorRepository = competitorRepository;
        this.competitorEventRepository = competitorEventRepository;
        this.detectedChangeRepository = detectedChangeRepository;
        this.alertRepository = alertRepository;
    }

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary() {
        Instant weekStart = startOfWeek();
        return new DashboardSummaryResponse(
                competitorRepository.count(),
                competitorRepository.countByActiveTrue(),
                competitorEventRepository.countByCreatedAtGreaterThanEqual(weekStart),
                alertRepository.countByReadAtIsNullAndDismissedAtIsNull()
        );
    }

    @Transactional(readOnly = true)
    public Page<EventFeedItemResponse> getFeed(
            Long competitorId,
            RiskLevel urgencyLevel,
            LocalDate fromDate,
            LocalDate toDate,
            Pageable pageable
    ) {
        Instant fromInstant = fromDate != null
                ? fromDate.atStartOfDay(ZoneOffset.UTC).toInstant()
                : Instant.EPOCH;
        Instant toInstant = toDate != null
                ? toDate.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant()
                : Instant.now().plusSeconds(86400);

        return competitorEventRepository.findFeed(competitorId, urgencyLevel, fromInstant, toInstant, pageable)
                .map(event -> {
                    event.getCompetitor().getName();
                    event.getDetectedChange().getSourceUrl();
                    return EventFeedItemResponse.from(event);
                });
    }

    @Transactional(readOnly = true)
    public List<CompetitorHealthResponse> getCompetitorHealth() {
        Instant weekStart = startOfWeek();
        List<Competitor> competitors = competitorRepository.findAllByOrderByNameAsc();
        List<CompetitorHealthResponse> results = new ArrayList<>();

        for (Competitor competitor : competitors) {
            int totalSources = competitor.getSources().size();
            int activeSources = (int) competitor.getSources().stream().filter(CompetitorSource::isActive).count();
            long eventsThisWeek = competitorEventRepository.countByCompetitorIdAndCreatedAtGreaterThanEqual(
                    competitor.getId(),
                    weekStart
            );
            long significantChangesThisWeek = detectedChangeRepository
                    .countByCompetitorIdAndChangeStatusAndDetectedAtGreaterThanEqual(
                            competitor.getId(),
                            ChangeStatus.SIGNIFICANT,
                            weekStart
                    );

            RiskLevel highestUrgency = competitorEventRepository.findRecentWithUrgency(competitor.getId(), weekStart)
                    .stream()
                    .map(CompetitorEvent::getUrgencyLevel)
                    .max(urgencyComparator())
                    .orElse(null);

            Instant lastEventAt = competitorEventRepository.findTopByCompetitorIdOrderByCreatedAtDesc(competitor.getId())
                    .map(CompetitorEvent::getCreatedAt)
                    .orElse(null);
            Instant lastChangeAt = detectedChangeRepository.findTopByCompetitorIdOrderByDetectedAtDesc(competitor.getId())
                    .map(DetectedChange::getDetectedAt)
                    .orElse(null);

            CompetitorHealthResponse.HealthStatus healthStatus = resolveHealthStatus(
                    competitor.isActive(),
                    activeSources,
                    highestUrgency,
                    significantChangesThisWeek
            );

            results.add(new CompetitorHealthResponse(
                    competitor.getId(),
                    competitor.getName(),
                    competitor.isActive(),
                    totalSources,
                    activeSources,
                    eventsThisWeek,
                    significantChangesThisWeek,
                    highestUrgency,
                    lastEventAt,
                    lastChangeAt,
                    healthStatus
            ));
        }

        results.sort(Comparator
                .comparing((CompetitorHealthResponse item) -> healthRank(item.healthStatus()))
                .thenComparing(CompetitorHealthResponse::competitorName, String.CASE_INSENSITIVE_ORDER));
        return results;
    }

    @Transactional(readOnly = true)
    public CompetitorIntelligenceResponse getCompetitorIntelligence(Long competitorId) {
        Competitor competitor = competitorRepository.findById(competitorId)
                .orElseThrow(() -> new NotFoundException("Competitor not found"));

        List<CompetitorEventSummaryResponse> recentEvents = competitorEventRepository
                .findByCompetitorIdOrderByCreatedAtDesc(competitorId, PageRequest.of(0, 20))
                .map(CompetitorEventSummaryResponse::from)
                .getContent();

        Map<Long, CompetitorEvent> eventsByChangeId = new HashMap<>();
        competitorEventRepository.findByCompetitorIdOrderByCreatedAtDesc(competitorId, PageRequest.of(0, 100))
                .forEach(event -> eventsByChangeId.put(event.getDetectedChange().getId(), event));

        List<SourceActivityBreakdownResponse> sourceBreakdown = competitor.getSources().stream()
                .map(source -> new SourceActivityBreakdownResponse(
                        source.getId(),
                        source.getSourceType(),
                        source.getSourceUrl(),
                        source.isActive(),
                        detectedChangeRepository.countByCompetitorSourceId(source.getId()),
                        detectedChangeRepository.countByCompetitorSourceIdAndChangeStatus(
                                source.getId(),
                                ChangeStatus.SIGNIFICANT
                        ),
                        detectedChangeRepository.findTopByCompetitorSourceIdOrderByDetectedAtDesc(source.getId())
                                .map(DetectedChange::getDetectedAt)
                                .orElse(null)
                ))
                .sorted(Comparator.comparing(SourceActivityBreakdownResponse::significantChanges).reversed())
                .toList();

        List<TimelineItemResponse> timeline = detectedChangeRepository
                .findByCompetitorIdOrderByDetectedAtDesc(competitorId, PageRequest.of(0, 50))
                .stream()
                .map(change -> {
                    CompetitorEvent event = eventsByChangeId.get(change.getId());
                    return new TimelineItemResponse(
                            change.getId(),
                            event != null ? event.getId() : null,
                            change.getSourceType(),
                            change.getSourceUrl(),
                            change.getChangeStatus(),
                            change.getSummary(),
                            event != null ? event.getUrgencyLevel() : null,
                            change.getDetectedAt()
                    );
                })
                .toList();

        return new CompetitorIntelligenceResponse(recentEvents, sourceBreakdown, timeline);
    }

    private static Instant startOfWeek() {
        return LocalDate.now(ZoneOffset.UTC).minusDays(7).atStartOfDay(ZoneOffset.UTC).toInstant();
    }

    private static Comparator<RiskLevel> urgencyComparator() {
        return Comparator.comparingInt(DashboardService::urgencyRank);
    }

    private static int urgencyRank(RiskLevel level) {
        if (level == null) {
            return -1;
        }
        return switch (level) {
            case HIGH -> 3;
            case MEDIUM -> 2;
            case LOW -> 1;
        };
    }

    private static int healthRank(CompetitorHealthResponse.HealthStatus status) {
        return switch (status) {
            case CRITICAL -> 0;
            case WATCH -> 1;
            case STABLE -> 2;
            case INACTIVE -> 3;
        };
    }

    private static CompetitorHealthResponse.HealthStatus resolveHealthStatus(
            boolean active,
            int activeSources,
            RiskLevel highestUrgency,
            long significantChangesThisWeek
    ) {
        if (!active || activeSources == 0) {
            return CompetitorHealthResponse.HealthStatus.INACTIVE;
        }
        if (highestUrgency == RiskLevel.HIGH) {
            return CompetitorHealthResponse.HealthStatus.CRITICAL;
        }
        if (highestUrgency == RiskLevel.MEDIUM || significantChangesThisWeek > 0) {
            return CompetitorHealthResponse.HealthStatus.WATCH;
        }
        return CompetitorHealthResponse.HealthStatus.STABLE;
    }
}
