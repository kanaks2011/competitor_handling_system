package com.example.competitor.alert;

import com.example.competitor.event.AnalysisStatus;
import com.example.competitor.event.CompetitorEventRepository;
import com.example.competitor.event.RiskLevel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class AlertBackfillRunner {

    private static final Logger log = LoggerFactory.getLogger(AlertBackfillRunner.class);

    private final CompetitorEventRepository competitorEventRepository;
    private final AlertRepository alertRepository;
    private final AlertService alertService;

    public AlertBackfillRunner(
            CompetitorEventRepository competitorEventRepository,
            AlertRepository alertRepository,
            AlertService alertService
    ) {
        this.competitorEventRepository = competitorEventRepository;
        this.alertRepository = alertRepository;
        this.alertService = alertService;
    }

    @Async
    @EventListener(ApplicationReadyEvent.class)
    public void backfillOnStartup() {
        var events = competitorEventRepository.findByAnalysisStatus(AnalysisStatus.DONE);
        int created = 0;
        int emailed = 0;

        for (var event : events) {
            if (event.getUrgencyLevel() != RiskLevel.HIGH) {
                continue;
            }

            if (alertRepository.findByCompetitorEventId(event.getId()).isEmpty()) {
                try {
                    alertService.evaluateAfterAnalysis(event.getId());
                    created++;
                } catch (Exception ex) {
                    log.error("Alert backfill failed for event {}", event.getId(), ex);
                }
            }
        }

        for (var alert : alertRepository.findAll()) {
            if (!alert.isEmailSent()) {
                try {
                    alertService.sendEmailForEvent(alert.getCompetitorEvent().getId());
                    emailed++;
                } catch (Exception ex) {
                    log.error("Alert email backfill failed for alert {}", alert.getId(), ex);
                }
            }
        }

        if (created > 0 || emailed > 0) {
            log.info("Alert backfill complete: {} alert(s) created, {} email(s) attempted", created, emailed);
        }
    }
}
