package com.example.competitor.mail;

import com.example.competitor.alert.Alert;
import com.example.competitor.config.MailProperties;
import com.example.competitor.event.AnalysisStatus;
import com.example.competitor.event.CompetitorEvent;
import com.example.competitor.notification.NotificationRecipientService;
import com.example.competitor.response.GeneratedResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class AlertEmailService {

    private static final Logger log = LoggerFactory.getLogger(AlertEmailService.class);

    private final OutboundMailService outboundMailService;
    private final MailProperties mailProperties;
    private final NotificationRecipientService recipientService;

    public AlertEmailService(
            OutboundMailService outboundMailService,
            MailProperties mailProperties,
            NotificationRecipientService recipientService
    ) {
        this.outboundMailService = outboundMailService;
        this.mailProperties = mailProperties;
        this.recipientService = recipientService;
    }

    public void sendHighUrgencyAlert(Alert alert, CompetitorEvent event, GeneratedResponse response) {
        if (!mailProperties.enabled()) {
            log.info("Mail disabled; skipping alert email for alert {}", alert.getId());
            return;
        }

        List<String> recipients = recipientService.getAlertRecipientEmails();
        if (recipients.isEmpty()) {
            throw new IllegalStateException("No alert recipients configured. Add recipients in Settings.");
        }

        if (!StringUtils.hasText(mailProperties.from())) {
            throw new IllegalStateException("Mail sender address is not configured (MAIL_FROM)");
        }

        try {
            outboundMailService.sendHtml(
                    recipients,
                    "[HIGH] Competitor alert: " + event.getCompetitor().getName(),
                    buildBody(alert, event, response)
            );
            log.info("Sent HIGH urgency alert email to {} recipient(s) for event {}", recipients.size(), event.getId());
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to send alert email: " + ex.getMessage(), ex);
        }
    }

    private String buildBody(Alert alert, CompetitorEvent event, GeneratedResponse response) {
        var change = event.getDetectedChange();
        String eventUrl = mailProperties.frontendBaseUrl() + "/events/" + event.getId();

        StringBuilder html = new StringBuilder();
        html.append("<html><body style=\"font-family:Arial,sans-serif;line-height:1.5;color:#111827;\">");
        html.append("<h2 style=\"color:#b91c1c;\">HIGH urgency competitor event</h2>");
        html.append("<p><strong>Competitor:</strong> ").append(escape(event.getCompetitor().getName())).append("</p>");
        html.append("<p><strong>Source:</strong> ").append(escape(event.getCompetitorSource().getSourceType().name()))
                .append(" — <a href=\"").append(escape(change.getSourceUrl())).append("\">")
                .append(escape(change.getSourceUrl())).append("</a></p>");
        html.append("<h3>What changed</h3>");
        html.append("<p>").append(escape(nullToDash(change.getSummary()))).append("</p>");
        html.append("<h3>AI analysis</h3>");
        html.append("<ul>");
        html.append("<li><strong>Change type:</strong> ").append(escape(nullToDash(event.getChangeType()))).append("</li>");
        html.append("<li><strong>Main message:</strong> ").append(escape(nullToDash(event.getMainMessage()))).append("</li>");
        html.append("<li><strong>Sales risk:</strong> ").append(escape(formatRisk(event.getSalesRisk()))).append("</li>");
        html.append("<li><strong>Urgency:</strong> ").append(escape(formatRisk(event.getUrgencyLevel()))).append("</li>");
        html.append("</ul>");

        html.append("<h3>Response suggestions</h3>");
        if (response != null && response.getStatus() == AnalysisStatus.DONE) {
            appendResponseSection(html, "Counter positioning", response.getCounterPositioning());
            appendResponseSection(html, "Battlecard update", response.getBattlecardUpdate());
            appendResponseSection(html, "Campaign idea", response.getCampaignIdea());
            appendResponseSection(html, "Social post idea", response.getSocialPostIdea());
            appendResponseSection(html, "Email angle", response.getEmailAngle());
            appendResponseSection(html, "Objection handling", response.getObjectionHandlingNote());
        } else {
            html.append("<p><em>Response suggestions are still being generated. View the event in the app for the full playbook.</em></p>");
        }

        html.append("<p style=\"margin-top:1.5rem;\"><a href=\"").append(escape(eventUrl))
                .append("\" style=\"background:#4f46e5;color:#fff;padding:0.6rem 1rem;text-decoration:none;border-radius:0.5rem;\">")
                .append("View event in app</a></p>");
        html.append("</body></html>");
        return html.toString();
    }

    private void appendResponseSection(StringBuilder html, String label, String value) {
        html.append("<p><strong>").append(escape(label)).append(":</strong><br/>")
                .append(escape(nullToDash(value)).replace("\n", "<br/>"))
                .append("</p>");
    }

    private static String nullToDash(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }

    private static String formatRisk(com.example.competitor.event.RiskLevel level) {
        return level != null ? level.name() : "—";
    }

    private static String escape(String value) {
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
