package com.example.competitor.scheduler;

import com.example.competitor.scheduler.dto.ScheduleConfigResponse;
import com.example.competitor.scheduler.dto.UpdateScheduleConfigRequest;
import com.example.competitor.exception.NotFoundException;
import jakarta.annotation.PostConstruct;
import org.quartz.CronScheduleBuilder;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.quartz.TriggerKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Date;
import java.util.TimeZone;

@Service
public class SchedulerService {

    private static final Logger log = LoggerFactory.getLogger(SchedulerService.class);

    public static final String JOB_NAME = "scheduledCrawlJob";
    public static final String JOB_GROUP = "competitor-crawl";
    public static final String TRIGGER_NAME = "scheduledCrawlTrigger";
    public static final String TRIGGER_GROUP = "competitor-crawl";

    private final ScheduleConfigRepository scheduleConfigRepository;
    private final Scheduler quartzScheduler;
    private final ScheduledCrawlRunner scheduledCrawlRunner;

    public SchedulerService(
            ScheduleConfigRepository scheduleConfigRepository,
            Scheduler quartzScheduler,
            ScheduledCrawlRunner scheduledCrawlRunner
    ) {
        this.scheduleConfigRepository = scheduleConfigRepository;
        this.quartzScheduler = quartzScheduler;
        this.scheduledCrawlRunner = scheduledCrawlRunner;
    }

    @PostConstruct
    void initScheduler() throws SchedulerException {
        JobDetail jobDetail = JobBuilder.newJob(ScheduledCrawlQuartzJob.class)
                .withIdentity(JOB_NAME, JOB_GROUP)
                .storeDurably()
                .build();
        if (!quartzScheduler.checkExists(jobDetail.getKey())) {
            quartzScheduler.addJob(jobDetail, true);
        }
        scheduleConfigRepository.findFirstByOrderByIdAsc()
                .ifPresent(config -> {
                    try {
                        applySchedule(config);
                    } catch (SchedulerException ex) {
                        log.error("Failed to initialize crawl scheduler", ex);
                    }
                });
    }

    @Transactional(readOnly = true)
    public ScheduleConfigResponse getConfig() throws SchedulerException {
        return toResponse(getRequiredConfig());
    }

    @Transactional
    public ScheduleConfigResponse updateConfig(UpdateScheduleConfigRequest request) throws SchedulerException {
        ScheduleConfig config = getRequiredConfig();
        config.setEnabled(request.enabled());
        config.setFrequency(request.frequency());
        config.setRunHour(request.runHour());
        config.setRunMinute(request.runMinute());
        config.setDayOfWeek(request.frequency() == ScheduleFrequency.WEEKLY ? request.dayOfWeek() : null);
        config.setTimezone(request.timezone());
        validateConfig(config);

        ScheduleConfig saved = scheduleConfigRepository.save(config);
        applySchedule(saved);
        return toResponse(saved);
    }

    @Transactional
    public void runScheduledCrawlNow() {
        scheduledCrawlRunner.executeScheduledCrawl(CrawlTriggerType.MANUAL);
    }

    private void applySchedule(ScheduleConfig config) throws SchedulerException {
        TriggerKey triggerKey = TriggerKey.triggerKey(TRIGGER_NAME, TRIGGER_GROUP);
        if (quartzScheduler.checkExists(triggerKey)) {
            quartzScheduler.unscheduleJob(triggerKey);
        }

        if (!config.isEnabled()) {
            log.info("Automated crawl scheduler disabled");
            return;
        }

        String cronExpression = buildCronExpression(config);
        TimeZone timeZone = TimeZone.getTimeZone(ZoneId.of(config.getTimezone()));

        Trigger trigger = TriggerBuilder.newTrigger()
                .withIdentity(triggerKey)
                .forJob(JobKey.jobKey(JOB_NAME, JOB_GROUP))
                .withSchedule(CronScheduleBuilder.cronSchedule(cronExpression).inTimeZone(timeZone))
                .build();

        quartzScheduler.scheduleJob(trigger);
        Instant nextFire = readNextFireTime();
        log.info(
                "Scheduled crawl configured: cron={} timezone={} nextFire={}",
                cronExpression,
                config.getTimezone(),
                nextFire
        );
    }

    private ScheduleConfigResponse toResponse(ScheduleConfig config) throws SchedulerException {
        return ScheduleConfigResponse.from(config, readNextFireTime(), isTriggerRegistered());
    }

    private Instant readNextFireTime() throws SchedulerException {
        TriggerKey triggerKey = TriggerKey.triggerKey(TRIGGER_NAME, TRIGGER_GROUP);
        if (!quartzScheduler.checkExists(triggerKey)) {
            return null;
        }
        Trigger trigger = quartzScheduler.getTrigger(triggerKey);
        if (trigger == null) {
            return null;
        }
        Date next = trigger.getNextFireTime();
        return next != null ? next.toInstant() : null;
    }

    private boolean isTriggerRegistered() throws SchedulerException {
        return quartzScheduler.checkExists(TriggerKey.triggerKey(TRIGGER_NAME, TRIGGER_GROUP));
    }

    String buildCronExpression(ScheduleConfig config) {
        int minute = config.getRunMinute();
        int hour = config.getRunHour();
        return switch (config.getFrequency()) {
            case DAILY, EVERY_2_DAYS -> String.format("0 %d %d * * ?", minute, hour);
            case WEEKLY -> String.format("0 %d %d ? * %d", minute, hour, toQuartzDayOfWeek(config.getDayOfWeek()));
        };
    }

    private int toQuartzDayOfWeek(Integer dayOfWeek) {
        if (dayOfWeek == null) {
            throw new IllegalArgumentException("Day of week is required for weekly schedule");
        }
        DayOfWeek dow = DayOfWeek.of(dayOfWeek);
        return switch (dow) {
            case SUNDAY -> 1;
            case MONDAY -> 2;
            case TUESDAY -> 3;
            case WEDNESDAY -> 4;
            case THURSDAY -> 5;
            case FRIDAY -> 6;
            case SATURDAY -> 7;
        };
    }

    private void validateConfig(ScheduleConfig config) {
        if (config.getRunHour() < 0 || config.getRunHour() > 23) {
            throw new IllegalArgumentException("Hour must be between 0 and 23");
        }
        if (config.getRunMinute() < 0 || config.getRunMinute() > 59) {
            throw new IllegalArgumentException("Minute must be between 0 and 59");
        }
        ZoneId.of(config.getTimezone());
        if (config.getFrequency() == ScheduleFrequency.WEEKLY
                && (config.getDayOfWeek() == null || config.getDayOfWeek() < 1 || config.getDayOfWeek() > 7)) {
            throw new IllegalArgumentException("Day of week is required for weekly schedule");
        }
    }

    private ScheduleConfig getRequiredConfig() {
        return scheduleConfigRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new NotFoundException("Schedule configuration not found"));
    }
}
