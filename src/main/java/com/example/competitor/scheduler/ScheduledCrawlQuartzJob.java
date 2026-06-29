package com.example.competitor.scheduler;

import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@DisallowConcurrentExecution
public class ScheduledCrawlQuartzJob implements Job {

    private static final Logger log = LoggerFactory.getLogger(ScheduledCrawlQuartzJob.class);

    @Autowired
    private ScheduledCrawlCoordinator scheduledCrawlCoordinator;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        try {
            scheduledCrawlCoordinator.executeDueScheduledCrawl();
        } catch (Exception ex) {
            log.error("Quartz scheduled crawl job failed", ex);
            throw new JobExecutionException(ex);
        }
    }
}
