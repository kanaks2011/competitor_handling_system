package com.example.competitor.response;

import com.example.competitor.event.AnalysisStatus;
import com.example.competitor.event.CompetitorEvent;
import com.example.competitor.event.CompetitorEventRepository;
import com.example.competitor.exception.NotFoundException;
import com.example.competitor.ai.AiClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class ResponseGenerationService {

    private static final Logger log = LoggerFactory.getLogger(ResponseGenerationService.class);

    private final CompetitorEventRepository competitorEventRepository;
    private final GeneratedResponseRepository generatedResponseRepository;
    private final AiClient aiClient;
    private final ApplicationEventPublisher eventPublisher;

    public ResponseGenerationService(
            CompetitorEventRepository competitorEventRepository,
            GeneratedResponseRepository generatedResponseRepository,
            AiClient aiClient,
            ApplicationEventPublisher eventPublisher
    ) {
        this.competitorEventRepository = competitorEventRepository;
        this.generatedResponseRepository = generatedResponseRepository;
        this.aiClient = aiClient;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public GeneratedResponse generateForEvent(Long competitorEventId) {
        return generateForEvent(competitorEventId, false);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public GeneratedResponse generateForEvent(Long competitorEventId, boolean force) {
        CompetitorEvent event = competitorEventRepository.findById(competitorEventId)
                .orElseThrow(() -> new NotFoundException("Competitor event not found"));

        if (event.getAnalysisStatus() != AnalysisStatus.DONE) {
            throw new IllegalArgumentException("Event analysis must be complete before generating responses");
        }

        GeneratedResponse response = getOrCreateResponse(event);

        if (response.getStatus() == AnalysisStatus.DONE && !force) {
            eventPublisher.publishEvent(new ResponseGenerationCompletedEvent(competitorEventId));
            return response;
        }

        boolean hadSuccessfulContent = response.getStatus() == AnalysisStatus.DONE
                && response.getCounterPositioning() != null;

        response.setStatus(AnalysisStatus.PENDING);
        response.setErrorMessage(null);

        try {
            String prompt = buildPrompt(event);
            var result = aiClient.generateResponses(prompt);

            response.setStatus(AnalysisStatus.DONE);
            response.setCounterPositioning(result.counterPositioning());
            response.setBattlecardUpdate(result.battlecardUpdate());
            response.setCampaignIdea(result.campaignIdea());
            response.setSocialPostIdea(result.socialPostIdea());
            response.setEmailAngle(result.emailAngle());
            response.setObjectionHandlingNote(result.objectionHandlingNote());
            response.setRawResponse(result.rawResponse());
            response.setErrorMessage(null);
            response.setGeneratedAt(Instant.now());

            GeneratedResponse saved = generatedResponseRepository.save(response);
            log.info("Generated responses for event {}", competitorEventId);
            eventPublisher.publishEvent(new ResponseGenerationCompletedEvent(competitorEventId));
            return saved;
        } catch (Exception ex) {
            log.error("Response generation failed for event {}", competitorEventId, ex);
            if (hadSuccessfulContent) {
                response.setStatus(AnalysisStatus.DONE);
            } else {
                response.setStatus(AnalysisStatus.FAILED);
            }
            response.setErrorMessage(ex.getMessage());
            response.setGeneratedAt(Instant.now());
            GeneratedResponse saved = generatedResponseRepository.save(response);
            if (saved.getStatus() == AnalysisStatus.DONE) {
                eventPublisher.publishEvent(new ResponseGenerationCompletedEvent(competitorEventId));
            }
            return saved;
        }
    }

    private GeneratedResponse getOrCreateResponse(CompetitorEvent event) {
        return generatedResponseRepository.findByCompetitorEventId(event.getId())
                .orElseGet(() -> {
                    try {
                        return createPendingResponse(event);
                    } catch (DataIntegrityViolationException ex) {
                        return generatedResponseRepository.findByCompetitorEventId(event.getId())
                                .orElseThrow(() -> ex);
                    }
                });
    }

    private GeneratedResponse createPendingResponse(CompetitorEvent event) {
        GeneratedResponse response = new GeneratedResponse();
        response.setCompetitorEvent(event);
        response.setStatus(AnalysisStatus.PENDING);
        return generatedResponseRepository.save(response);
    }

    private String buildPrompt(CompetitorEvent event) {
        return """
                You are a sales and marketing strategist.
                A competitor made this move. Generate practical, ready-to-use responses for our team.
                Return JSON only. Keep each value as a plain string with no line breaks.
                Use this exact shape:
                {
                  "counterPositioning": "...",
                  "battlecardUpdate": "...",
                  "campaignIdea": "...",
                  "socialPostIdea": "...",
                  "emailAngle": "...",
                  "objectionHandlingNote": "..."
                }

                Competitor: %s
                Source type: %s
                Source URL: %s
                Change type: %s
                Main message: %s
                Target audience: %s
                Offer: %s
                CTA: %s
                Positioning angle: %s
                Sales risk: %s
                Urgency level: %s
                """.formatted(
                event.getCompetitor().getName(),
                event.getCompetitorSource().getSourceType(),
                event.getDetectedChange().getSourceUrl(),
                nullToDash(event.getChangeType()),
                nullToDash(event.getMainMessage()),
                nullToDash(event.getTargetAudience()),
                nullToDash(event.getOffer()),
                nullToDash(event.getCta()),
                nullToDash(event.getPositioningAngle()),
                event.getSalesRisk() != null ? event.getSalesRisk().name() : "UNKNOWN",
                event.getUrgencyLevel() != null ? event.getUrgencyLevel().name() : "UNKNOWN"
        );
    }

    private static String nullToDash(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }
}
