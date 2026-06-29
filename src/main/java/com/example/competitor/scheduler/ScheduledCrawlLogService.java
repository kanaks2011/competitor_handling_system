package com.example.competitor.scheduler;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class ScheduledCrawlLogService {

    private final CrawlLogRepository crawlLogRepository;
    private final ScheduleConfigRepository scheduleConfigRepository;

    public ScheduledCrawlLogService(
            CrawlLogRepository crawlLogRepository,
            ScheduleConfigRepository scheduleConfigRepository
    ) {
        this.crawlLogRepository = crawlLogRepository;
        this.scheduleConfigRepository = scheduleConfigRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Long startLog(CrawlTriggerType triggerType) {
        CrawlLog crawlLog = new CrawlLog();
        crawlLog.setTriggerType(triggerType);
        crawlLog.setStatus(CrawlLogStatus.RUNNING);
        crawlLog.setStartedAt(Instant.now());
        return crawlLogRepository.save(crawlLog).getId();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateCompetitorsTotal(Long crawlLogId, int total) {
        CrawlLog crawlLog = crawlLogRepository.findById(crawlLogId).orElseThrow();
        crawlLog.setCompetitorsTotal(total);
        crawlLogRepository.save(crawlLog);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void finishLog(
            Long crawlLogId,
            int success,
            int failed,
            int skipped,
            CrawlLogStatus status,
            String errorMessage
    ) {
        CrawlLog crawlLog = crawlLogRepository.findById(crawlLogId).orElseThrow();
        crawlLog.setCompetitorsSuccess(success);
        crawlLog.setCompetitorsFailed(failed);
        crawlLog.setCompetitorsSkipped(skipped);
        crawlLog.setFinishedAt(Instant.now());
        crawlLog.setStatus(status);
        crawlLog.setErrorMessage(errorMessage);
        crawlLogRepository.save(crawlLog);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void failLog(Long crawlLogId, String errorMessage) {
        CrawlLog crawlLog = crawlLogRepository.findById(crawlLogId).orElseThrow();
        crawlLog.setStatus(CrawlLogStatus.FAILED);
        crawlLog.setFinishedAt(Instant.now());
        crawlLog.setErrorMessage(errorMessage);
        crawlLogRepository.save(crawlLog);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markScheduleLastRun(Long configId) {
        ScheduleConfig config = scheduleConfigRepository.findById(configId).orElseThrow();
        config.setLastRunAt(Instant.now());
        scheduleConfigRepository.save(config);
    }
}
