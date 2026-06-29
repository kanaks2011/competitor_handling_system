package com.example.competitor.response;

import com.example.competitor.event.AnalysisStatus;
import com.example.competitor.event.CompetitorEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class ResponseBackfillRunner {

    private static final Logger log = LoggerFactory.getLogger(ResponseBackfillRunner.class);

    private final CompetitorEventRepository competitorEventRepository;
    private final GeneratedResponseRepository generatedResponseRepository;
    private final ResponseGenerationService responseGenerationService;

    public ResponseBackfillRunner(
            CompetitorEventRepository competitorEventRepository,
            GeneratedResponseRepository generatedResponseRepository,
            ResponseGenerationService responseGenerationService
    ) {
        this.competitorEventRepository = competitorEventRepository;
        this.generatedResponseRepository = generatedResponseRepository;
        this.responseGenerationService = responseGenerationService;
    }

    @Async
    @EventListener(ApplicationReadyEvent.class)
    public void backfillOnStartup() {
        var events = competitorEventRepository.findByAnalysisStatus(AnalysisStatus.DONE);
        int backfilled = 0;

        for (var event : events) {
            if (generatedResponseRepository.findByCompetitorEventId(event.getId()).isPresent()) {
                continue;
            }
            try {
                responseGenerationService.generateForEvent(event.getId());
                backfilled++;
            } catch (Exception ex) {
                log.error("Backfill failed for event {}", event.getId(), ex);
            }
        }

        if (backfilled > 0) {
            log.info("Backfilled generated responses for {} event(s)", backfilled);
        }
    }
}
