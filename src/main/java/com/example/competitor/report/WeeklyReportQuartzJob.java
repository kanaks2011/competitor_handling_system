package com.example.competitor.report;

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
public class WeeklyReportQuartzJob implements Job {

    private static final Logger log = LoggerFactory.getLogger(WeeklyReportQuartzJob.class);

    @Autowired
    private WeeklyReportService weeklyReportService;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        try {
            log.info("Quartz weekly report job started");
            weeklyReportService.generateAndSendReport();
            log.info("Quartz weekly report job completed");
        } catch (Exception ex) {
            log.error("Quartz weekly report job failed", ex);
            throw new JobExecutionException(ex);
        }
    }
}
