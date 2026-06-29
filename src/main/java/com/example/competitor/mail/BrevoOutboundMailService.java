package com.example.competitor.mail;

import com.example.competitor.config.MailProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BrevoOutboundMailService implements OutboundMailService {

    private final RestClient restClient;
    private final MailProperties mailProperties;

    public BrevoOutboundMailService(MailProperties mailProperties) {
        this.mailProperties = mailProperties;
        this.restClient = RestClient.builder()
                .baseUrl("https://api.brevo.com")
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader("api-key", mailProperties.brevoApiKey())
                .build();
    }

    @Override
    public void sendHtml(List<String> recipients, String subject, String htmlBody) {
        if (!StringUtils.hasText(mailProperties.brevoApiKey())) {
            throw new IllegalStateException("Brevo API key is not configured (BREVO_API_KEY)");
        }
        if (!StringUtils.hasText(mailProperties.from())) {
            throw new IllegalStateException("Mail sender address is not configured (MAIL_FROM)");
        }

        List<Map<String, String>> to = recipients.stream()
                .map(email -> Map.of("email", email))
                .collect(Collectors.toList());

        Map<String, Object> body = Map.of(
                "sender", Map.of(
                        "email", mailProperties.from(),
                        "name", mailProperties.fromName()
                ),
                "to", to,
                "subject", subject,
                "htmlContent", htmlBody
        );

        try {
            restClient.post()
                    .uri("/v3/smtp/email")
                    .body(body)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, res) -> {
                        throw new IllegalStateException(
                                "Brevo email failed with status " + res.getStatusCode()
                        );
                    })
                    .toBodilessEntity();
        } catch (IllegalStateException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to send email via Brevo: " + ex.getMessage(), ex);
        }
    }
}
