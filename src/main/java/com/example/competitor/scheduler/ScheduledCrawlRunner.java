package com.example.competitor.scheduler;

import com.example.competitor.competitor.Competitor;
import com.example.competitor.competitor.CompetitorRepository;
import com.example.competitor.competitor.CompetitorSourceRepository;
import com.example.competitor.crawl.CrawlService;
import com.example.competitor.event.PendingAnalysisService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ScheduledCrawlRunner {

    private static final Logger log = LoggerFactory.getLogger(ScheduledCrawlRunner.class);

    private final ScheduleConfigRepository scheduleConfigRepository;
    private final CompetitorRepository competitorRepository;
    private final CompetitorSourceRepository sourceRepository;
    private final CrawlService crawlService;
    private final PendingAnalysisService pendingAnalysisService;
    private final ScheduledCrawlLogService crawlLogService;

    public ScheduledCrawlRunner(
            ScheduleConfigRepository scheduleConfigRepository,
            CompetitorRepository competitorRepository,
            CompetitorSourceRepository sourceRepository,
            CrawlService crawlService,
            PendingAnalysisService pendingAnalysisService,
            ScheduledCrawlLogService crawlLogService
    ) {
        this.scheduleConfigRepository = scheduleConfigRepository;
        this.competitorRepository = competitorRepository;
        this.sourceRepository = sourceRepository;
        this.crawlService = crawlService;
        this.pendingAnalysisService = pendingAnalysisService;
        this.crawlLogService = crawlLogService;
    }

    public void executeScheduledCrawl(CrawlTriggerType triggerType) {
        ScheduleConfig config = scheduleConfigRepository.findFirstByOrderByIdAsc().orElse(null);
        if (config == null) {
            return;
        }
        if (triggerType == CrawlTriggerType.SCHEDULED && !config.isEnabled()) {
            return;
        }

        Long crawlLogId = crawlLogService.startLog(triggerType);
        int success = 0;
        int failed = 0;
        int skipped = 0;

        try {
            List<Competitor> competitors = competitorRepository.findByActiveTrueOrderByNameAsc();
            crawlLogService.updateCompetitorsTotal(crawlLogId, competitors.size());

            for (Competitor competitor : competitors) {
                long activeSources = sourceRepository.countActiveByCompetitorId(competitor.getId());
                if (activeSources == 0) {
                    skipped++;
                    continue;
                }

                CrawlService.ScheduledCrawlResult result = crawlService.runCrawlScheduled(competitor.getId());
                switch (result) {
                    case SUCCESS -> success++;
                    case FAILED -> failed++;
                    case SKIPPED_RUNNING, SKIPPED_NO_SOURCES -> skipped++;
                }
            }

            CrawlLogStatus status;
            String errorMessage = null;
            if (competitors.isEmpty()) {
                status = CrawlLogStatus.SKIPPED;
                errorMessage = "No active competitors to crawl";
            } else if (failed > 0 && success == 0) {
                status = CrawlLogStatus.FAILED;
                errorMessage = "All competitor crawls failed or were skipped";
            } else {
                status = CrawlLogStatus.DONE;
            }

            crawlLogService.finishLog(crawlLogId, success, failed, skipped, status, errorMessage);

            if (triggerType == CrawlTriggerType.SCHEDULED) {
                crawlLogService.markScheduleLastRun(config.getId());
            }
        } catch (Exception ex) {
            log.error("Scheduled crawl batch failed", ex);
            crawlLogService.failLog(crawlLogId, ex.getMessage());
        }

        pendingAnalysisService.processPendingAfterScheduledCrawl();
    }
}
