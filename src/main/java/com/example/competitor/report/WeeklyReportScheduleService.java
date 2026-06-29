package com.example.competitor.report;

import com.example.competitor.exception.NotFoundException;
import com.example.competitor.report.dto.UpdateWeeklyReportConfigRequest;
import com.example.competitor.report.dto.WeeklyReportConfigResponse;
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
public class WeeklyReportScheduleService {

    private static final Logger log = LoggerFactory.getLogger(WeeklyReportScheduleService.class);

    public static final String JOB_NAME = "weeklyReportJob";
    public static final String JOB_GROUP = "competitor-reports";
    public static final String TRIGGER_NAME = "weeklyReportTrigger";
    public static final String TRIGGER_GROUP = "competitor-reports";

    private final WeeklyReportConfigRepository configRepository;
    private final Scheduler quartzScheduler;

    public WeeklyReportScheduleService(
            WeeklyReportConfigRepository configRepository,
            Scheduler quartzScheduler
    ) {
        this.configRepository = configRepository;
        this.quartzScheduler = quartzScheduler;
    }

    @PostConstruct
    void initScheduler() throws SchedulerException {
        JobDetail jobDetail = JobBuilder.newJob(WeeklyReportQuartzJob.class)
                .withIdentity(JOB_NAME, JOB_GROUP)
                .storeDurably()
                .build();

        if (!quartzScheduler.checkExists(jobDetail.getKey())) {
            quartzScheduler.addJob(jobDetail, true);
        }

        configRepository.findFirstByOrderByIdAsc()
                .ifPresent(config -> {
                    try {
                        applySchedule(config);
                    } catch (SchedulerException ex) {
                        log.error("Failed to initialize weekly report scheduler", ex);
                    }
                });
    }

    @Transactional(readOnly = true)
    public WeeklyReportConfigResponse getConfig() throws SchedulerException {
        return toResponse(getRequiredConfig());
    }

    @Transactional
    public WeeklyReportConfigResponse updateConfig(UpdateWeeklyReportConfigRequest request) throws SchedulerException {
        WeeklyReportConfig config = getRequiredConfig();
        config.setEnabled(request.enabled());
        config.setDayOfWeek(request.dayOfWeek());
        config.setRunHour(request.runHour());
        config.setRunMinute(request.runMinute());
        config.setTimezone(request.timezone());
        validateConfig(config);

        WeeklyReportConfig saved = configRepository.save(config);
        applySchedule(saved);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public String getTimezone() {
        return getRequiredConfig().getTimezone();
    }

    private void applySchedule(WeeklyReportConfig config) throws SchedulerException {
        TriggerKey triggerKey = TriggerKey.triggerKey(TRIGGER_NAME, TRIGGER_GROUP);
        if (quartzScheduler.checkExists(triggerKey)) {
            quartzScheduler.unscheduleJob(triggerKey);
        }

        if (!config.isEnabled()) {
            log.info("Weekly report scheduler disabled");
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

        Date next = trigger.getNextFireTime();
        log.info(
                "Weekly report scheduler configured: cron={} timezone={} nextFire={}",
                cronExpression,
                config.getTimezone(),
                next != null ? next.toInstant() : null
        );
    }

    private WeeklyReportConfigResponse toResponse(WeeklyReportConfig config) throws SchedulerException {
        return WeeklyReportConfigResponse.from(config, readNextFireTime(), isTriggerRegistered());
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

    String buildCronExpression(WeeklyReportConfig config) {
        return String.format(
                "0 %d %d ? * %d",
                config.getRunMinute(),
                config.getRunHour(),
                toQuartzDayOfWeek(config.getDayOfWeek())
        );
    }

    private int toQuartzDayOfWeek(int dayOfWeek) {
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

    private void validateConfig(WeeklyReportConfig config) {
        if (config.getRunHour() < 0 || config.getRunHour() > 23) {
            throw new IllegalArgumentException("Hour must be between 0 and 23");
        }
        if (config.getRunMinute() < 0 || config.getRunMinute() > 59) {
            throw new IllegalArgumentException("Minute must be between 0 and 59");
        }
        if (config.getDayOfWeek() < 1 || config.getDayOfWeek() > 7) {
            throw new IllegalArgumentException("Day of week must be between 1 and 7");
        }
        ZoneId.of(config.getTimezone());
    }

    private WeeklyReportConfig getRequiredConfig() {
        return configRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new NotFoundException("Weekly report configuration not found"));
    }
}
