package com.example.competitor.scheduler;

import com.example.competitor.scheduler.dto.CrawlLogResponse;
import com.example.competitor.scheduler.dto.ScheduleConfigResponse;
import com.example.competitor.scheduler.dto.UpdateScheduleConfigRequest;
import jakarta.validation.Valid;
import org.quartz.SchedulerException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/scheduler")
public class SchedulerController {

    private final SchedulerService schedulerService;
    private final CrawlLogService crawlLogService;

    public SchedulerController(SchedulerService schedulerService, CrawlLogService crawlLogService) {
        this.schedulerService = schedulerService;
        this.crawlLogService = crawlLogService;
    }

    @GetMapping("/config")
    public ScheduleConfigResponse getConfig() throws SchedulerException {
        return schedulerService.getConfig();
    }

    @PutMapping("/config")
    public ScheduleConfigResponse updateConfig(@Valid @RequestBody UpdateScheduleConfigRequest request)
            throws SchedulerException {
        return schedulerService.updateConfig(request);
    }

    @PostMapping("/run-now")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void runNow() {
        schedulerService.runScheduledCrawlNow();
    }

    @GetMapping("/logs")
    public Page<CrawlLogResponse> getLogs(Pageable pageable) {
        return crawlLogService.getLogs(pageable);
    }
}
