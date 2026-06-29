package com.example.competitor.event;

import com.example.competitor.competitor.CompetitorRepository;
import com.example.competitor.event.dto.CompetitorEventDetailResponse;
import com.example.competitor.event.dto.CompetitorEventSummaryResponse;
import com.example.competitor.exception.NotFoundException;
import com.example.competitor.response.GeneratedResponse;
import com.example.competitor.response.GeneratedResponseRepository;
import com.example.competitor.response.ResponseGenerationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CompetitorEventService {

    private final CompetitorEventRepository competitorEventRepository;
    private final CompetitorRepository competitorRepository;
    private final GeneratedResponseRepository generatedResponseRepository;
    private final GeminiAnalysisService geminiAnalysisService;
    private final ResponseGenerationService responseGenerationService;

    public CompetitorEventService(
            CompetitorEventRepository competitorEventRepository,
            CompetitorRepository competitorRepository,
            GeneratedResponseRepository generatedResponseRepository,
            GeminiAnalysisService geminiAnalysisService,
            ResponseGenerationService responseGenerationService
    ) {
        this.competitorEventRepository = competitorEventRepository;
        this.competitorRepository = competitorRepository;
        this.generatedResponseRepository = generatedResponseRepository;
        this.geminiAnalysisService = geminiAnalysisService;
        this.responseGenerationService = responseGenerationService;
    }

    @Transactional(readOnly = true)
    public Page<CompetitorEventSummaryResponse> listByCompetitor(Long competitorId, Pageable pageable) {
        if (!competitorRepository.existsById(competitorId)) {
            throw new NotFoundException("Competitor not found");
        }
        return competitorEventRepository.findByCompetitorIdOrderByCreatedAtDesc(competitorId, pageable)
                .map(CompetitorEventSummaryResponse::from);
    }

    @Transactional(readOnly = true)
    public CompetitorEventDetailResponse getEvent(Long id) {
        CompetitorEvent event = competitorEventRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Competitor event not found"));
        return toDetail(event);
    }

    @Transactional(readOnly = true)
    public CompetitorEventDetailResponse getByDetectedChange(Long detectedChangeId) {
        CompetitorEvent event = competitorEventRepository.findByDetectedChangeId(detectedChangeId)
                .orElseThrow(() -> new NotFoundException("No analysis found for this change"));
        return toDetail(event);
    }

    @Transactional
    public CompetitorEventDetailResponse analyzeChange(Long detectedChangeId) {
        CompetitorEvent event = geminiAnalysisService.analyzeChange(detectedChangeId, true);
        return getEvent(event.getId());
    }

    @Transactional
    public CompetitorEventDetailResponse regenerateResponses(Long eventId) {
        if (!competitorEventRepository.existsById(eventId)) {
            throw new NotFoundException("Competitor event not found");
        }
        responseGenerationService.generateForEvent(eventId, true);
        return getEvent(eventId);
    }

    private CompetitorEventDetailResponse toDetail(CompetitorEvent event) {
        event.getCompetitor().getName();
        event.getDetectedChange().getId();
        GeneratedResponse response = generatedResponseRepository.findByCompetitorEventId(event.getId()).orElse(null);
        return CompetitorEventDetailResponse.from(event, response);
    }
}
