package com.example.competitor.ops;

import com.example.competitor.alert.AlertRepository;
import com.example.competitor.change.DetectedChangeRepository;
import com.example.competitor.config.AiProperties;
import com.example.competitor.config.FirecrawlProperties;
import com.example.competitor.config.GeminiProperties;
import com.example.competitor.config.MailProperties;
import com.example.competitor.config.OpenAiProperties;
import com.example.competitor.event.AnalysisStatus;
import com.example.competitor.event.CompetitorEventRepository;
import com.example.competitor.ops.dto.CrawlLogSummary;
import com.example.competitor.ops.dto.DependencyInfo;
import com.example.competitor.ops.dto.OpsStatusResponse;
import com.example.competitor.ops.dto.PipelineMetrics;
import com.example.competitor.report.WeeklyReportRepository;
import com.example.competitor.response.GeneratedResponseRepository;
import com.example.competitor.scheduler.CrawlLog;
import com.example.competitor.scheduler.CrawlLogRepository;
import com.example.competitor.scheduler.SchedulerService;
import com.example.competitor.scheduler.dto.ScheduleConfigResponse;
import org.quartz.SchedulerException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class OpsStatusService {

    private final DetectedChangeRepository detectedChangeRepository;
    private final CompetitorEventRepository competitorEventRepository;
    private final GeneratedResponseRepository generatedResponseRepository;
    private final AlertRepository alertRepository;
    private final WeeklyReportRepository weeklyReportRepository;
    private final CrawlLogRepository crawlLogRepository;
    private final SchedulerService schedulerService;
    private final MailProperties mailProperties;
    private final AiProperties aiProperties;
    private final OpenAiProperties openAiProperties;
    private final GeminiProperties geminiProperties;
    private final FirecrawlProperties firecrawlProperties;

    public OpsStatusService(
            DetectedChangeRepository detectedChangeRepository,
            CompetitorEventRepository competitorEventRepository,
            GeneratedResponseRepository generatedResponseRepository,
            AlertRepository alertRepository,
            WeeklyReportRepository weeklyReportRepository,
            CrawlLogRepository crawlLogRepository,
            SchedulerService schedulerService,
            MailProperties mailProperties,
            AiProperties aiProperties,
            OpenAiProperties openAiProperties,
            GeminiProperties geminiProperties,
            FirecrawlProperties firecrawlProperties
    ) {
        this.detectedChangeRepository = detectedChangeRepository;
        this.competitorEventRepository = competitorEventRepository;
        this.generatedResponseRepository = generatedResponseRepository;
        this.alertRepository = alertRepository;
        this.weeklyReportRepository = weeklyReportRepository;
        this.crawlLogRepository = crawlLogRepository;
        this.schedulerService = schedulerService;
        this.mailProperties = mailProperties;
        this.aiProperties = aiProperties;
        this.openAiProperties = openAiProperties;
        this.geminiProperties = geminiProperties;
        this.firecrawlProperties = firecrawlProperties;
    }

    @Transactional(readOnly = true)
    public OpsStatusResponse getStatus() {
        PipelineMetrics pipeline = buildPipelineMetrics();
        List<DependencyInfo> dependencies = buildDependencies();
        ScheduleConfigResponse scheduler = readSchedulerConfig();
        CrawlLogSummary lastCrawl = readLastCrawl();

        String overallStatus = resolveOverallStatus(pipeline, dependencies);

        return new OpsStatusResponse(
                Instant.now(),
                overallStatus,
                pipeline,
                dependencies,
                scheduler,
                lastCrawl
        );
    }

    private PipelineMetrics buildPipelineMetrics() {
        long awaitingAnalysis = detectedChangeRepository.findSignificantChangesAwaitingAnalysis().size();
        long analysisPending = competitorEventRepository.countByAnalysisStatus(AnalysisStatus.PENDING);
        long analysisFailed = competitorEventRepository.countByAnalysisStatus(AnalysisStatus.FAILED);
        long responsesPending = generatedResponseRepository.countByStatus(AnalysisStatus.PENDING);
        long responsesFailed = generatedResponseRepository.countByStatus(AnalysisStatus.FAILED);
        long alertsEmailPending = alertRepository.countByEmailSentFalse();
        long alertsEmailFailed = alertRepository.countByEmailSentFalseAndEmailErrorIsNotNull();
        long weeklyReportsEmailFailed = weeklyReportRepository.countByEmailErrorIsNotNull();

        boolean healthy = awaitingAnalysis == 0
                && analysisPending == 0
                && analysisFailed == 0
                && responsesPending == 0
                && responsesFailed == 0
                && alertsEmailFailed == 0
                && weeklyReportsEmailFailed == 0;

        return new PipelineMetrics(
                awaitingAnalysis,
                analysisPending,
                analysisFailed,
                responsesPending,
                responsesFailed,
                alertsEmailPending,
                alertsEmailFailed,
                weeklyReportsEmailFailed,
                healthy
        );
    }

    private List<DependencyInfo> buildDependencies() {
        List<DependencyInfo> dependencies = new ArrayList<>();
        dependencies.add(buildDatabaseDependency());
        dependencies.add(buildAiDependency());
        dependencies.add(buildFirecrawlDependency());
        dependencies.add(buildMailDependency());
        return dependencies;
    }

    private DependencyInfo buildDatabaseDependency() {
        return DependencyInfo.ok("database", "PostgreSQL connection pool active");
    }

    private DependencyInfo buildAiDependency() {
        if (aiProperties.useOpenAi()) {
            if (!StringUtils.hasText(openAiProperties.apiKey())) {
                return DependencyInfo.error("openai", "OPENAI_API_KEY is not configured");
            }
            return DependencyInfo.ok("openai", "Provider openai · model " + openAiProperties.model());
        }
        if (!StringUtils.hasText(geminiProperties.apiKey())) {
            return DependencyInfo.error("gemini", "GEMINI_API_KEY is not configured");
        }
        return DependencyInfo.ok("gemini", "Provider gemini · model " + geminiProperties.model());
    }

    private DependencyInfo buildFirecrawlDependency() {
        if (!StringUtils.hasText(firecrawlProperties.apiKey())) {
            return DependencyInfo.error("firecrawl", "FIRECRAWL_API_KEY is not configured");
        }
        return DependencyInfo.ok("firecrawl", "API key configured · " + firecrawlProperties.baseUrl());
    }

    private DependencyInfo buildMailDependency() {
        if (!mailProperties.enabled()) {
            return DependencyInfo.disabled("mail", "Mail disabled (MAIL_ENABLED=false)");
        }
        if (!StringUtils.hasText(mailProperties.from())) {
            return DependencyInfo.warning("mail", "MAIL_FROM is not configured");
        }
        if (mailProperties.useBrevo()) {
            if (!StringUtils.hasText(mailProperties.brevoApiKey())) {
                return DependencyInfo.warning("mail", "Brevo provider selected but BREVO_API_KEY is missing");
            }
            return DependencyInfo.ok("mail", "Brevo HTTPS · from " + mailProperties.from());
        }
        return DependencyInfo.ok(
                "mail",
                "SMTP " + mailProperties.smtpHost() + ":" + mailProperties.smtpPort() + " · from " + mailProperties.from()
        );
    }

    private ScheduleConfigResponse readSchedulerConfig() {
        try {
            return schedulerService.getConfig();
        } catch (SchedulerException ex) {
            return null;
        }
    }

    private CrawlLogSummary readLastCrawl() {
        return crawlLogRepository.findFirstByOrderByStartedAtDesc()
                .map(this::toCrawlSummary)
                .orElse(null);
    }

    private CrawlLogSummary toCrawlSummary(CrawlLog log) {
        return new CrawlLogSummary(
                log.getId(),
                log.getTriggerType(),
                log.getStatus(),
                log.getStartedAt(),
                log.getFinishedAt(),
                log.getCompetitorsTotal(),
                log.getCompetitorsSuccess(),
                log.getCompetitorsFailed(),
                log.getCompetitorsSkipped(),
                log.getErrorMessage()
        );
    }

    private static String resolveOverallStatus(PipelineMetrics pipeline, List<DependencyInfo> dependencies) {
        boolean dependencyError = dependencies.stream().anyMatch(d -> "ERROR".equals(d.status()));
        if (dependencyError) {
            return "ERROR";
        }
        if (!pipeline.pipelineHealthy()) {
            return "DEGRADED";
        }
        boolean dependencyWarning = dependencies.stream().anyMatch(d -> "WARNING".equals(d.status()));
        if (dependencyWarning) {
            return "DEGRADED";
        }
        return "OK";
    }
}
