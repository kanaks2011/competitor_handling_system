package com.example.competitor.ops;

import com.example.competitor.config.AiProperties;
import com.example.competitor.config.MailProperties;
import com.example.competitor.config.OpenAiProperties;
import com.example.competitor.ops.dto.DependencyProbeResult;
import com.example.competitor.ops.dto.OpsProbeResponse;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

@Service
public class DependencyProbeService {

    private static final int PROBE_TIMEOUT_MS = 8_000;

    private final MailProperties mailProperties;
    private final AiProperties aiProperties;
    private final OpenAiProperties openAiProperties;
    private final JavaMailSender javaMailSender;

    public DependencyProbeService(
            MailProperties mailProperties,
            AiProperties aiProperties,
            OpenAiProperties openAiProperties,
            JavaMailSender javaMailSender
    ) {
        this.mailProperties = mailProperties;
        this.aiProperties = aiProperties;
        this.openAiProperties = openAiProperties;
        this.javaMailSender = javaMailSender;
    }

    public OpsProbeResponse probe() {
        List<DependencyProbeResult> results = new ArrayList<>();
        if (aiProperties.useOpenAi() && StringUtils.hasText(openAiProperties.apiKey())) {
            results.add(probeOpenAi());
        }
        if (mailProperties.enabled() && !mailProperties.useBrevo()) {
            results.add(probeSmtp());
        }
        return new OpsProbeResponse(Instant.now(), results);
    }

    private DependencyProbeResult probeOpenAi() {
        long started = System.currentTimeMillis();
        try {
            RestClient client = RestClient.builder()
                    .baseUrl(openAiProperties.baseUrl())
                    .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + openAiProperties.apiKey())
                    .build();

            client.get()
                    .uri("/models")
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, res) -> {
                        throw new IllegalStateException("HTTP " + res.getStatusCode());
                    })
                    .toBodilessEntity();

            return new DependencyProbeResult(
                    "openai",
                    true,
                    "OpenAI API reachable",
                    System.currentTimeMillis() - started
            );
        } catch (Exception ex) {
            return new DependencyProbeResult(
                    "openai",
                    false,
                    ex.getMessage(),
                    System.currentTimeMillis() - started
            );
        }
    }

    private DependencyProbeResult probeSmtp() {
        long started = System.currentTimeMillis();
        try {
            if (!(javaMailSender instanceof JavaMailSenderImpl mailSenderImpl)) {
                return new DependencyProbeResult("smtp", false, "SMTP sender not available", elapsed(started));
            }

            Properties props = mailSenderImpl.getJavaMailProperties();
            props.put("mail.smtp.connectiontimeout", String.valueOf(PROBE_TIMEOUT_MS));
            props.put("mail.smtp.timeout", String.valueOf(PROBE_TIMEOUT_MS));

            Session session = mailSenderImpl.getSession();
            boolean useSsl = "true".equalsIgnoreCase(props.getProperty("mail.smtp.ssl.enable"));
            String protocol = useSsl ? "smtps" : "smtp";
            Transport transport = session.getTransport(protocol);
            String username = mailSenderImpl.getUsername();
            String password = mailSenderImpl.getPassword();
            if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
                return new DependencyProbeResult(
                        "smtp",
                        false,
                        "MAIL_USERNAME or MAIL_PASSWORD not configured",
                        elapsed(started)
                );
            }
            transport.connect(username, password);
            transport.close();
            return new DependencyProbeResult(
                    "smtp",
                    true,
                    "SMTP connection successful (" + protocol + ")",
                    elapsed(started)
            );
        } catch (Exception ex) {
            return new DependencyProbeResult(
                    "smtp",
                    false,
                    ex.getMessage(),
                    elapsed(started)
            );
        }
    }

    private static long elapsed(long started) {
        return System.currentTimeMillis() - started;
    }
}
