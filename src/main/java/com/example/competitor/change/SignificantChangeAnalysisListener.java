package com.example.competitor.change;

import com.example.competitor.event.GeminiAnalysisService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class SignificantChangeAnalysisListener {

    private static final Logger log = LoggerFactory.getLogger(SignificantChangeAnalysisListener.class);

    private final GeminiAnalysisService geminiAnalysisService;

    public SignificantChangeAnalysisListener(GeminiAnalysisService geminiAnalysisService) {
        this.geminiAnalysisService = geminiAnalysisService;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onSignificantChange(SignificantChangeDetectedEvent event) {
        try {
            log.info("Auto-analyzing significant change {}", event.detectedChangeId());
            geminiAnalysisService.analyzeChange(event.detectedChangeId());
        } catch (Exception ex) {
            log.error("AI analysis failed for change {}", event.detectedChangeId(), ex);
        }
    }
}
