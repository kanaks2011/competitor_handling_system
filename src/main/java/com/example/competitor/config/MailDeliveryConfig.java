package com.example.competitor.config;

import com.example.competitor.mail.BrevoOutboundMailService;
import com.example.competitor.mail.OutboundMailService;
import com.example.competitor.mail.SmtpOutboundMailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MailDeliveryConfig {

    private static final Logger log = LoggerFactory.getLogger(MailDeliveryConfig.class);

    @Bean
    OutboundMailService outboundMailService(
            MailProperties mailProperties,
            SmtpOutboundMailService smtpOutboundMailService,
            BrevoOutboundMailService brevoOutboundMailService
    ) {
        if (mailProperties.useBrevo()) {
            log.info("Mail delivery: Brevo HTTPS API (port 443) — use when office blocks SMTP");
            return brevoOutboundMailService;
        }
        log.info("Mail delivery: SMTP {}:{}", mailProperties.smtpHost(), mailProperties.smtpPort());
        return smtpOutboundMailService;
    }
}
