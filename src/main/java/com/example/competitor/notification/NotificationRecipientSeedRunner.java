package com.example.competitor.notification;

import com.example.competitor.config.MailProperties;
import com.example.competitor.notification.dto.CreateNotificationRecipientRequest;
import com.example.competitor.notification.dto.NotificationRecipientResponse;
import com.example.competitor.notification.dto.UpdateNotificationRecipientRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationRecipientSeedRunner {

    private static final Logger log = LoggerFactory.getLogger(NotificationRecipientSeedRunner.class);

    private final NotificationRecipientRepository recipientRepository;
    private final MailProperties mailProperties;

    public NotificationRecipientSeedRunner(
            NotificationRecipientRepository recipientRepository,
            MailProperties mailProperties
    ) {
        this.recipientRepository = recipientRepository;
        this.mailProperties = mailProperties;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void seedFromEnvIfEmpty() {
        if (recipientRepository.count() > 0) {
            return;
        }

        int seeded = 0;
        for (String email : NotificationRecipientService.parseEnvRecipients(mailProperties.alertRecipients())) {
            if (recipientRepository.existsByEmailIgnoreCase(email)) {
                continue;
            }
            NotificationRecipient recipient = new NotificationRecipient();
            recipient.setEmail(email);
            recipient.setAlertEnabled(true);
            recipient.setWeeklyReportEnabled(
                    NotificationRecipientService.parseEnvRecipients(mailProperties.weeklyReportRecipients()).contains(email)
            );
            recipient.setActive(true);
            recipientRepository.save(recipient);
            seeded++;
        }

        for (String email : NotificationRecipientService.parseEnvRecipients(mailProperties.weeklyReportRecipients())) {
            if (recipientRepository.existsByEmailIgnoreCase(email)) {
                continue;
            }
            NotificationRecipient recipient = new NotificationRecipient();
            recipient.setEmail(email);
            recipient.setAlertEnabled(false);
            recipient.setWeeklyReportEnabled(true);
            recipient.setActive(true);
            recipientRepository.save(recipient);
            seeded++;
        }

        if (seeded > 0) {
            log.info("Seeded {} notification recipient(s) from mail.env", seeded);
        }
    }
}
