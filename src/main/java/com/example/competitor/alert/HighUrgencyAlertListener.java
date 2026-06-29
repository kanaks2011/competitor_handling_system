package com.example.competitor.alert;

import com.example.competitor.event.EventAnalysisCompletedEvent;
import com.example.competitor.response.ResponseGenerationCompletedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class HighUrgencyAlertListener {

    private static final Logger log = LoggerFactory.getLogger(HighUrgencyAlertListener.class);

    private final AlertService alertService;

    public HighUrgencyAlertListener(AlertService alertService) {
        this.alertService = alertService;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onAnalysisCompleted(EventAnalysisCompletedEvent event) {
        try {
            alertService.evaluateAfterAnalysis(event.competitorEventId());
        } catch (Exception ex) {
            log.error("Alert evaluation failed for event {}", event.competitorEventId(), ex);
        }
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onResponsesCompleted(ResponseGenerationCompletedEvent event) {
        try {
            alertService.sendEmailForEvent(event.competitorEventId());
        } catch (Exception ex) {
            log.error("Alert email failed for event {}", event.competitorEventId(), ex);
        }
    }
}
