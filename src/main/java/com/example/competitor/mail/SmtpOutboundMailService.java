package com.example.competitor.mail;

import com.example.competitor.config.MailProperties;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import jakarta.mail.internet.MimeMessage;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class SmtpOutboundMailService implements OutboundMailService {

    private final JavaMailSender mailSender;
    private final MailProperties mailProperties;

    public SmtpOutboundMailService(JavaMailSender mailSender, MailProperties mailProperties) {
        this.mailSender = mailSender;
        this.mailProperties = mailProperties;
    }

    @Override
    public void sendHtml(List<String> recipients, String subject, String htmlBody) {
        if (!StringUtils.hasText(mailProperties.from())) {
            throw new IllegalStateException("Mail sender address is not configured (MAIL_FROM)");
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, StandardCharsets.UTF_8.name());
            helper.setFrom(mailProperties.from(), mailProperties.fromName());
            helper.setTo(recipients.toArray(String[]::new));
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(message);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to send email via SMTP: " + ex.getMessage(), ex);
        }
    }
}
