package com.example.competitor.change;

import com.example.competitor.event.AiAnalysisService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class SignificantChangeAnalysisListener {

    private static final Logger log = LoggerFactory.getLogger(SignificantChangeAnalysisListener.class);

    private final AiAnalysisService aiAnalysisService;

    public SignificantChangeAnalysisListener(AiAnalysisService aiAnalysisService) {
        this.aiAnalysisService = aiAnalysisService;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onSignificantChange(SignificantChangeDetectedEvent event) {
        try {
            log.info("Auto-analyzing significant change {}", event.detectedChangeId());
            aiAnalysisService.analyzeChange(event.detectedChangeId());
        } catch (Exception ex) {
            log.error("AI analysis failed for change {}", event.detectedChangeId(), ex);
        }
    }
}
