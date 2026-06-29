package com.example.competitor.alert;

import com.example.competitor.alert.dto.AlertSummaryResponse;
import com.example.competitor.alert.dto.UnreadAlertCountResponse;
import com.example.competitor.event.CompetitorEvent;
import com.example.competitor.event.CompetitorEventRepository;
import com.example.competitor.event.RiskLevel;
import com.example.competitor.exception.NotFoundException;
import com.example.competitor.mail.AlertEmailService;
import com.example.competitor.response.GeneratedResponse;
import com.example.competitor.response.GeneratedResponseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class AlertService {

    private static final Logger log = LoggerFactory.getLogger(AlertService.class);

    private final AlertRepository alertRepository;
    private final CompetitorEventRepository competitorEventRepository;
    private final GeneratedResponseRepository generatedResponseRepository;
    private final AlertEmailService alertEmailService;

    public AlertService(
            AlertRepository alertRepository,
            CompetitorEventRepository competitorEventRepository,
            GeneratedResponseRepository generatedResponseRepository,
            AlertEmailService alertEmailService
    ) {
        this.alertRepository = alertRepository;
        this.competitorEventRepository = competitorEventRepository;
        this.generatedResponseRepository = generatedResponseRepository;
        this.alertEmailService = alertEmailService;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void evaluateAfterAnalysis(Long competitorEventId) {
        CompetitorEvent event = competitorEventRepository.findById(competitorEventId)
                .orElseThrow(() -> new NotFoundException("Competitor event not found"));

        if (event.getUrgencyLevel() != RiskLevel.HIGH) {
            return;
        }

        Alert alert = alertRepository.findByCompetitorEventId(competitorEventId)
                .orElseGet(() -> createAlert(event));

        log.info("HIGH urgency alert {} ready for event {}", alert.getId(), competitorEventId);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void sendEmailForEvent(Long competitorEventId) {
        Alert alert = alertRepository.findByCompetitorEventId(competitorEventId).orElse(null);
        if (alert == null || alert.isEmailSent()) {
            return;
        }

        CompetitorEvent event = alert.getCompetitorEvent();
        event.getCompetitor().getName();
        event.getDetectedChange().getSummary();
        GeneratedResponse response = generatedResponseRepository.findByCompetitorEventId(competitorEventId).orElse(null);

        try {
            alertEmailService.sendHighUrgencyAlert(alert, event, response);
            alert.setEmailSent(true);
            alert.setEmailSentAt(Instant.now());
            alert.setEmailError(null);
        } catch (Exception ex) {
            log.error("Failed to send alert email for event {}", competitorEventId, ex);
            alert.setEmailError(ex.getMessage());
        }

        alertRepository.save(alert);
    }

    @Transactional(readOnly = true)
    public UnreadAlertCountResponse getUnreadCount() {
        return new UnreadAlertCountResponse(alertRepository.countByReadAtIsNullAndDismissedAtIsNull());
    }

    @Transactional(readOnly = true)
    public List<AlertSummaryResponse> getRecentUnread(int limit) {
        int size = Math.max(1, Math.min(limit, 20));
        return alertRepository.findByReadAtIsNullAndDismissedAtIsNullOrderByCreatedAtDesc(PageRequest.of(0, size))
                .stream()
                .map(this::toSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<AlertSummaryResponse> listAlerts(AlertFilter filter, Long competitorId, Pageable pageable) {
        Specification<Alert> spec = AlertSpecifications.withFilter(filter, competitorId);
        return alertRepository.findAll(spec, pageable).map(this::toSummary);
    }

    @Transactional
    public AlertSummaryResponse markAsRead(Long id) {
        Alert alert = getAlert(id);
        if (alert.getReadAt() == null) {
            alert.setReadAt(Instant.now());
        }
        return toSummary(alertRepository.save(alert));
    }

    @Transactional
    public AlertSummaryResponse markAsDismissed(Long id) {
        Alert alert = getAlert(id);
        alert.setDismissedAt(Instant.now());
        if (alert.getReadAt() == null) {
            alert.setReadAt(Instant.now());
        }
        return toSummary(alertRepository.save(alert));
    }

    @Transactional
    public void markAllAsRead() {
        List<Alert> unread = alertRepository.findByReadAtIsNullAndDismissedAtIsNullOrderByCreatedAtDesc(PageRequest.of(0, 500));
        Instant now = Instant.now();
        for (Alert alert : unread) {
            alert.setReadAt(now);
        }
        alertRepository.saveAll(unread);
    }

    private Alert createAlert(CompetitorEvent event) {
        Alert alert = new Alert();
        alert.setCompetitorEvent(event);
        alert.setCompetitor(event.getCompetitor());
        alert.setUrgencyLevel(event.getUrgencyLevel());
        alert.setTitle(buildTitle(event));
        alert.setSummary(buildSummary(event));
        return alertRepository.save(alert);
    }

    private String buildTitle(CompetitorEvent event) {
        String changeType = event.getChangeType();
        if (changeType != null && !changeType.isBlank()) {
            return "HIGH urgency: " + event.getCompetitor().getName() + " — " + changeType;
        }
        return "HIGH urgency: " + event.getCompetitor().getName();
    }

    private String buildSummary(CompetitorEvent event) {
        if (event.getMainMessage() != null && !event.getMainMessage().isBlank()) {
            return event.getMainMessage();
        }
        return event.getDetectedChange().getSummary();
    }

    private Alert getAlert(Long id) {
        return alertRepository.findById(id).orElseThrow(() -> new NotFoundException("Alert not found"));
    }

    private AlertSummaryResponse toSummary(Alert alert) {
        alert.getCompetitor().getName();
        alert.getCompetitorEvent().getId();
        return AlertSummaryResponse.from(alert);
    }
}
