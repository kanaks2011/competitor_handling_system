package com.example.competitor.event;

import com.example.competitor.change.DetectedChange;
import com.example.competitor.change.DetectedChangeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PendingAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(PendingAnalysisService.class);

    private final DetectedChangeRepository detectedChangeRepository;
    private final GeminiAnalysisService geminiAnalysisService;

    public PendingAnalysisService(
            DetectedChangeRepository detectedChangeRepository,
            GeminiAnalysisService geminiAnalysisService
    ) {
        this.detectedChangeRepository = detectedChangeRepository;
        this.geminiAnalysisService = geminiAnalysisService;
    }

    @Async
    public void processPendingAfterScheduledCrawl() {
        processPending("scheduled crawl");
    }

    @Async
    @EventListener(ApplicationReadyEvent.class)
    public void backfillOnStartup() {
        processPending("startup backfill");
    }

    private void processPending(String trigger) {
        List<DetectedChange> pending = detectedChangeRepository.findSignificantChangesAwaitingAnalysis();
        if (pending.isEmpty()) {
            return;
        }

        log.info("Processing {} significant change(s) awaiting AI analysis ({})", pending.size(), trigger);
        for (int i = 0; i < pending.size(); i++) {
            DetectedChange change = pending.get(i);
            try {
                if (i > 0) {
                    Thread.sleep(1_500);
                }
                geminiAnalysisService.analyzeChange(change.getId());
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                log.warn("Pending analysis interrupted after change {}", change.getId());
                return;
            } catch (Exception ex) {
                log.error("Pending analysis failed for change {}", change.getId(), ex);
            }
        }
    }
}
