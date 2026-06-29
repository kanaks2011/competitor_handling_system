package com.example.competitor.response;

import com.example.competitor.event.AnalysisStatus;
import com.example.competitor.event.CompetitorEventRepository;
import com.example.competitor.event.EventAnalysisCompletedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class EventAnalysisCompletedListener {

    private static final Logger log = LoggerFactory.getLogger(EventAnalysisCompletedListener.class);

    private final ResponseGenerationService responseGenerationService;

    public EventAnalysisCompletedListener(ResponseGenerationService responseGenerationService) {
        this.responseGenerationService = responseGenerationService;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onAnalysisCompleted(EventAnalysisCompletedEvent event) {
        try {
            responseGenerationService.generateForEvent(event.competitorEventId());
        } catch (Exception ex) {
            log.error("Response generation failed for event {}", event.competitorEventId(), ex);
        }
    }
}
