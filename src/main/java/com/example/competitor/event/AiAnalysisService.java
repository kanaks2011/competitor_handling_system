package com.example.competitor.event;

import com.example.competitor.ai.AiAnalysisResult;
import com.example.competitor.ai.AiClient;
import com.example.competitor.change.ChangeStatus;
import com.example.competitor.change.DetectedChange;
import com.example.competitor.change.DetectedChangeRepository;
import com.example.competitor.exception.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
public class AiAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(AiAnalysisService.class);

    private final DetectedChangeRepository detectedChangeRepository;
    private final CompetitorEventRepository competitorEventRepository;
    private final AiClient aiClient;
    private final ApplicationEventPublisher eventPublisher;

    public AiAnalysisService(
            DetectedChangeRepository detectedChangeRepository,
            CompetitorEventRepository competitorEventRepository,
            AiClient aiClient,
            ApplicationEventPublisher eventPublisher
    ) {
        this.detectedChangeRepository = detectedChangeRepository;
        this.competitorEventRepository = competitorEventRepository;
        this.aiClient = aiClient;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public CompetitorEvent analyzeChange(Long detectedChangeId) {
        return analyzeChange(detectedChangeId, false);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public CompetitorEvent analyzeChange(Long detectedChangeId, boolean force) {
        DetectedChange change = detectedChangeRepository.findById(detectedChangeId)
                .orElseThrow(() -> new NotFoundException("Detected change not found"));

        if (change.getChangeStatus() != ChangeStatus.SIGNIFICANT) {
            throw new IllegalArgumentException("AI analysis is only available for significant changes");
        }

        CompetitorEvent event = findOrCreateEvent(change);

        if (!force && (event.getAnalysisStatus() == AnalysisStatus.DONE
                || event.getAnalysisStatus() == AnalysisStatus.PENDING)) {
            log.debug("Skipping AI analysis for change {}; event {} is {}",
                    detectedChangeId, event.getId(), event.getAnalysisStatus());
            return event;
        }

        event.setAnalysisStatus(AnalysisStatus.PENDING);
        event.setErrorMessage(null);

        try {
            String prompt = buildPrompt(change);
            AiAnalysisResult result = aiClient.analyzeChange(prompt);

            event.setAnalysisStatus(AnalysisStatus.DONE);
            event.setChangeType(result.changeType());
            event.setMainMessage(result.mainMessage());
            event.setTargetAudience(result.targetAudience());
            event.setOffer(result.offer());
            event.setCta(result.cta());
            event.setPositioningAngle(result.positioningAngle());
            event.setSalesRisk(parseRiskLevel(result.salesRisk()));
            event.setUrgencyLevel(parseRiskLevel(result.urgencyLevel()));
            event.setRawResponse(result.rawResponse());
            event.setErrorMessage(null);
            event.setAnalyzedAt(Instant.now());

            CompetitorEvent saved = competitorEventRepository.save(event);
            log.info("AI analysis completed for change {} -> event {}", detectedChangeId, saved.getId());
            eventPublisher.publishEvent(new EventAnalysisCompletedEvent(saved.getId()));
            return saved;
        } catch (Exception ex) {
            log.error("AI analysis failed for change {}", detectedChangeId, ex);
            event.setAnalysisStatus(AnalysisStatus.FAILED);
            event.setErrorMessage(ex.getMessage());
            event.setAnalyzedAt(Instant.now());
            return competitorEventRepository.save(event);
        }
    }

    private CompetitorEvent findOrCreateEvent(DetectedChange change) {
        Optional<CompetitorEvent> existing = competitorEventRepository.findByDetectedChangeId(change.getId());
        if (existing.isPresent()) {
            return existing.get();
        }

        try {
            return createPendingEvent(change);
        } catch (DataIntegrityViolationException ex) {
            for (int attempt = 0; attempt < 10; attempt++) {
                Optional<CompetitorEvent> raced = competitorEventRepository.findByDetectedChangeId(change.getId());
                if (raced.isPresent()) {
                    return raced.get();
                }
                sleepBriefly();
            }
            throw ex;
        }
    }

    private CompetitorEvent createPendingEvent(DetectedChange change) {
        CompetitorEvent event = new CompetitorEvent();
        event.setDetectedChange(change);
        event.setCompetitor(change.getCompetitor());
        event.setCompetitorSource(change.getCompetitorSource());
        event.setAnalysisStatus(AnalysisStatus.PENDING);
        return competitorEventRepository.save(event);
    }

    private static void sleepBriefly() {
        try {
            Thread.sleep(300);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for concurrent analysis", ex);
        }
    }

    private String buildPrompt(DetectedChange change) {
        String competitorName = change.getCompetitor().getName();
        String diffText = change.getDiffUnified() != null && !change.getDiffUnified().isBlank()
                ? change.getDiffUnified()
                : change.getSummary();

        return """
                You are a competitive intelligence analyst.
                A competitor page has changed. Analyze the change below and return JSON only:
                {
                  "changeType": "...",
                  "mainMessage": "...",
                  "targetAudience": "...",
                  "offer": "...",
                  "cta": "...",
                  "positioningAngle": "...",
                  "salesRisk": "HIGH|MEDIUM|LOW",
                  "urgencyLevel": "HIGH|MEDIUM|LOW"
                }

                Competitor: %s
                Source type: %s
                Source URL: %s
                Change summary: %s

                Change detected:
                %s
                """.formatted(
                competitorName,
                change.getSourceType(),
                change.getSourceUrl(),
                change.getSummary(),
                diffText
        );
    }

    private RiskLevel parseRiskLevel(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return RiskLevel.valueOf(value.trim().toUpperCase());
    }
}
