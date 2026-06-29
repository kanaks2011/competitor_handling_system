package com.example.competitor.report;

import com.example.competitor.config.MailProperties;
import com.example.competitor.event.AnalysisStatus;
import com.example.competitor.event.CompetitorEvent;
import com.example.competitor.event.CompetitorEventRepository;
import com.example.competitor.event.RiskLevel;
import com.example.competitor.exception.NotFoundException;
import com.example.competitor.notification.NotificationRecipientService;
import com.example.competitor.report.dto.WeeklyReportDetailResponse;
import com.example.competitor.report.dto.WeeklyReportSummaryResponse;
import com.example.competitor.report.model.WeeklyReportCompetitorSection;
import com.example.competitor.report.model.WeeklyReportEventItem;
import com.example.competitor.report.model.WeeklyReportViewModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.example.competitor.mail.OutboundMailService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class WeeklyReportService {

    private static final Logger log = LoggerFactory.getLogger(WeeklyReportService.class);
    private static final DateTimeFormatter PERIOD_FORMAT =
            DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH);

    private final WeeklyReportRepository weeklyReportRepository;
    private final CompetitorEventRepository competitorEventRepository;
    private final NotificationRecipientService recipientService;
    private final TemplateEngine templateEngine;
    private final OutboundMailService outboundMailService;
    private final MailProperties mailProperties;
    private final WeeklyReportScheduleService weeklyReportScheduleService;

    public WeeklyReportService(
            WeeklyReportRepository weeklyReportRepository,
            CompetitorEventRepository competitorEventRepository,
            NotificationRecipientService recipientService,
            TemplateEngine templateEngine,
            OutboundMailService outboundMailService,
            MailProperties mailProperties,
            WeeklyReportScheduleService weeklyReportScheduleService
    ) {
        this.weeklyReportRepository = weeklyReportRepository;
        this.competitorEventRepository = competitorEventRepository;
        this.recipientService = recipientService;
        this.templateEngine = templateEngine;
        this.outboundMailService = outboundMailService;
        this.mailProperties = mailProperties;
        this.weeklyReportScheduleService = weeklyReportScheduleService;
    }

    @Transactional(readOnly = true)
    public Page<WeeklyReportSummaryResponse> listReports(Pageable pageable) {
        return weeklyReportRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(WeeklyReportSummaryResponse::from);
    }

    @Transactional(readOnly = true)
    public WeeklyReportDetailResponse getReport(Long id) {
        return WeeklyReportDetailResponse.from(getRequiredReport(id));
    }

    @Transactional
    public WeeklyReportDetailResponse generateAndSendReport() {
        Instant periodEnd = Instant.now();
        Instant periodStart = periodEnd.minusSeconds(7L * 24 * 60 * 60);
        return generateAndSendReport(periodStart, periodEnd);
    }

    @Transactional
    public WeeklyReportDetailResponse generateAndSendReport(Instant periodStart, Instant periodEnd) {
        ZoneId zoneId = ZoneId.of(weeklyReportScheduleService.getTimezone());
        WeeklyReportViewModel viewModel = buildViewModel(periodStart, periodEnd, zoneId);
        String html = renderHtml(viewModel);

        WeeklyReport report = new WeeklyReport();
        report.setPeriodStart(periodStart);
        report.setPeriodEnd(periodEnd);
        report.setTitle(viewModel.title());
        report.setHtmlContent(html);
        report.setEventCount(viewModel.totalEvents());
        report.setHighUrgencyCount(viewModel.highUrgencyEvents());
        report.setCompetitorCount(viewModel.competitorCount());
        report.setStatus(WeeklyReportStatus.GENERATED);

        WeeklyReport saved = weeklyReportRepository.save(report);
        sendReportEmail(saved, viewModel.periodLabel());
        return WeeklyReportDetailResponse.from(weeklyReportRepository.save(saved));
    }

    private WeeklyReportViewModel buildViewModel(Instant periodStart, Instant periodEnd, ZoneId zoneId) {
        List<CompetitorEvent> events = competitorEventRepository
                .findByAnalysisStatusAndCreatedAtGreaterThanEqualOrderByCreatedAtDesc(AnalysisStatus.DONE, periodStart)
                .stream()
                .filter(event -> !event.getCreatedAt().isAfter(periodEnd))
                .toList();

        Map<Long, List<WeeklyReportEventItem>> grouped = new LinkedHashMap<>();
        for (CompetitorEvent event : events) {
            event.getCompetitor().getName();
            event.getCompetitorSource().getSourceType();
            event.getDetectedChange().getSourceUrl();

            WeeklyReportEventItem item = new WeeklyReportEventItem(
                    event.getId(),
                    event.getChangeType(),
                    event.getMainMessage(),
                    event.getUrgencyLevel(),
                    event.getSalesRisk(),
                    event.getCompetitorSource().getSourceType().name(),
                    event.getDetectedChange().getSourceUrl(),
                    event.getCreatedAt()
            );
            grouped.computeIfAbsent(event.getCompetitor().getId(), key -> new ArrayList<>()).add(item);
        }

        List<WeeklyReportCompetitorSection> sections = grouped.entrySet().stream()
                .map(entry -> {
                    List<WeeklyReportEventItem> items = entry.getValue().stream()
                            .sorted(Comparator.comparingInt((WeeklyReportEventItem item) -> urgencyRank(item.urgencyLevel())).reversed()
                                    .thenComparing(WeeklyReportEventItem::createdAt, Comparator.reverseOrder()))
                            .toList();
                    String competitorName = events.stream()
                            .filter(event -> event.getCompetitor().getId().equals(entry.getKey()))
                            .findFirst()
                            .map(event -> event.getCompetitor().getName())
                            .orElse("Competitor");
                    RiskLevel highest = items.stream()
                            .map(WeeklyReportEventItem::urgencyLevel)
                            .filter(level -> level != null)
                            .max(Comparator.comparingInt(WeeklyReportService::urgencyRank))
                            .orElse(null);
                    return new WeeklyReportCompetitorSection(
                            entry.getKey(),
                            competitorName,
                            highest,
                            items.size(),
                            items
                    );
                })
                .sorted(Comparator.comparingInt((WeeklyReportCompetitorSection section) -> urgencyRank(section.highestUrgency())).reversed()
                        .thenComparing(WeeklyReportCompetitorSection::competitorName, String.CASE_INSENSITIVE_ORDER))
                .toList();

        int highUrgencyCount = (int) events.stream()
                .filter(event -> event.getUrgencyLevel() == RiskLevel.HIGH)
                .count();

        String periodLabel = PERIOD_FORMAT.format(periodStart.atZone(zoneId)) + " – "
                + PERIOD_FORMAT.format(periodEnd.atZone(zoneId));

        return new WeeklyReportViewModel(
                "Weekly Intelligence Report",
                periodLabel,
                PERIOD_FORMAT.format(Instant.now().atZone(zoneId)),
                mailProperties.frontendBaseUrl(),
                events.size(),
                highUrgencyCount,
                sections.size(),
                sections
        );
    }

    private String renderHtml(WeeklyReportViewModel viewModel) {
        Context context = new Context(Locale.ENGLISH);
        context.setVariable("report", viewModel);
        return templateEngine.process("weekly-report-email", context);
    }

    private void sendReportEmail(WeeklyReport report, String periodLabel) {
        if (!mailProperties.enabled()) {
            log.info("Mail disabled; weekly report {} saved without email", report.getId());
            report.setStatus(WeeklyReportStatus.GENERATED);
            return;
        }

        List<String> recipients = recipientService.getWeeklyReportRecipientEmails();
        if (recipients.isEmpty()) {
            report.setStatus(WeeklyReportStatus.FAILED);
            report.setEmailError("No weekly report recipients configured. Add recipients in Settings.");
            return;
        }

        if (!StringUtils.hasText(mailProperties.from())) {
            report.setStatus(WeeklyReportStatus.FAILED);
            report.setEmailError("Mail sender address is not configured (MAIL_FROM)");
            return;
        }

        try {
            outboundMailService.sendHtml(
                    recipients,
                    "Weekly Competitor Intelligence Report — " + periodLabel,
                    report.getHtmlContent()
            );

            report.setEmailSent(true);
            report.setEmailSentAt(Instant.now());
            report.setEmailError(null);
            report.setStatus(WeeklyReportStatus.SENT);
            log.info("Weekly report {} emailed to {} recipient(s)", report.getId(), recipients.size());
        } catch (Exception ex) {
            log.error("Failed to send weekly report {}", report.getId(), ex);
            report.setStatus(WeeklyReportStatus.FAILED);
            report.setEmailError(ex.getMessage());
        }
    }

    private WeeklyReport getRequiredReport(Long id) {
        return weeklyReportRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Weekly report not found"));
    }

    private static int urgencyRank(RiskLevel level) {
        if (level == null) {
            return 0;
        }
        return switch (level) {
            case HIGH -> 3;
            case MEDIUM -> 2;
            case LOW -> 1;
        };
    }
}
