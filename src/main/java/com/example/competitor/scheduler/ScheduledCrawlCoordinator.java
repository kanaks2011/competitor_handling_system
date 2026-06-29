package com.example.competitor.scheduler;

import com.example.competitor.exception.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class ScheduledCrawlCoordinator {

    private static final Logger log = LoggerFactory.getLogger(ScheduledCrawlCoordinator.class);

    private final ScheduleConfigRepository scheduleConfigRepository;
    private final ScheduledCrawlRunner scheduledCrawlRunner;

    public ScheduledCrawlCoordinator(
            ScheduleConfigRepository scheduleConfigRepository,
            ScheduledCrawlRunner scheduledCrawlRunner
    ) {
        this.scheduleConfigRepository = scheduleConfigRepository;
        this.scheduledCrawlRunner = scheduledCrawlRunner;
    }

    public void executeDueScheduledCrawl() {
        log.info("Quartz trigger fired — evaluating scheduled crawl");
        ScheduleConfig config = getRequiredConfig();
        if (!config.isEnabled()) {
            log.info("Scheduled crawl skipped: scheduler is disabled");
            return;
        }
        if (!shouldRunEveryTwoDays(config)) {
            log.info("Scheduled crawl skipped: every-2-days interval not reached (last run {})", config.getLastRunAt());
            return;
        }
        scheduledCrawlRunner.executeScheduledCrawl(CrawlTriggerType.SCHEDULED);
    }

    private boolean shouldRunEveryTwoDays(ScheduleConfig config) {
        if (config.getFrequency() != ScheduleFrequency.EVERY_2_DAYS) {
            return true;
        }
        if (config.getLastRunAt() == null) {
            return true;
        }
        return ChronoUnit.DAYS.between(config.getLastRunAt(), Instant.now()) >= 2;
    }

    private ScheduleConfig getRequiredConfig() {
        return scheduleConfigRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new NotFoundException("Schedule configuration not found"));
    }
}
