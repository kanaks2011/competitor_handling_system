package com.example.competitor.report;

import com.example.competitor.report.dto.UpdateWeeklyReportConfigRequest;
import com.example.competitor.report.dto.WeeklyReportConfigResponse;
import com.example.competitor.report.dto.WeeklyReportDetailResponse;
import com.example.competitor.report.dto.WeeklyReportSummaryResponse;
import jakarta.validation.Valid;
import org.quartz.SchedulerException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports/weekly")
public class WeeklyReportController {

    private final WeeklyReportService weeklyReportService;
    private final WeeklyReportScheduleService weeklyReportScheduleService;

    public WeeklyReportController(
            WeeklyReportService weeklyReportService,
            WeeklyReportScheduleService weeklyReportScheduleService
    ) {
        this.weeklyReportService = weeklyReportService;
        this.weeklyReportScheduleService = weeklyReportScheduleService;
    }

    @GetMapping("/config")
    public WeeklyReportConfigResponse getConfig() throws SchedulerException {
        return weeklyReportScheduleService.getConfig();
    }

    @PutMapping("/config")
    public WeeklyReportConfigResponse updateConfig(@Valid @RequestBody UpdateWeeklyReportConfigRequest request)
            throws SchedulerException {
        return weeklyReportScheduleService.updateConfig(request);
    }

    @GetMapping
    public Page<WeeklyReportSummaryResponse> listReports(Pageable pageable) {
        return weeklyReportService.listReports(pageable);
    }

    @GetMapping("/{id}")
    public WeeklyReportDetailResponse getReport(@PathVariable Long id) {
        return weeklyReportService.getReport(id);
    }

    @PostMapping("/generate")
    public WeeklyReportDetailResponse generateReport() {
        return weeklyReportService.generateAndSendReport();
    }
}
