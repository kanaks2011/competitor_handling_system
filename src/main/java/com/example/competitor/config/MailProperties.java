package com.example.competitor.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.mail")
public record MailProperties(
        boolean enabled,
        String provider,
        String from,
        String fromName,
        String alertRecipients,
        String weeklyReportRecipients,
        String frontendBaseUrl,
        String brevoApiKey,
        String smtpHost,
        int smtpPort
) {
    public boolean useBrevo() {
        return "brevo".equalsIgnoreCase(provider);
    }
}
