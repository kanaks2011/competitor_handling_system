package com.example.competitor.notification;

import com.example.competitor.config.MailProperties;
import com.example.competitor.exception.ConflictException;
import com.example.competitor.exception.NotFoundException;
import com.example.competitor.notification.dto.CreateNotificationRecipientRequest;
import com.example.competitor.notification.dto.NotificationRecipientResponse;
import com.example.competitor.notification.dto.UpdateNotificationRecipientRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.List;

@Service
public class NotificationRecipientService {

    private final NotificationRecipientRepository recipientRepository;
    private final MailProperties mailProperties;

    public NotificationRecipientService(
            NotificationRecipientRepository recipientRepository,
            MailProperties mailProperties
    ) {
        this.recipientRepository = recipientRepository;
        this.mailProperties = mailProperties;
    }

    @Transactional(readOnly = true)
    public List<NotificationRecipientResponse> listAll() {
        return recipientRepository.findAllByOrderByEmailAsc().stream()
                .map(NotificationRecipientResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<String> getAlertRecipientEmails() {
        List<String> emails = recipientRepository.findByActiveTrueAndAlertEnabledTrueOrderByEmailAsc().stream()
                .map(NotificationRecipient::getEmail)
                .toList();
        if (!emails.isEmpty()) {
            return emails;
        }
        return parseEnvRecipients(mailProperties.alertRecipients());
    }

    @Transactional(readOnly = true)
    public List<String> getWeeklyReportRecipientEmails() {
        List<String> emails = recipientRepository.findByActiveTrueAndWeeklyReportEnabledTrueOrderByEmailAsc().stream()
                .map(NotificationRecipient::getEmail)
                .toList();
        if (!emails.isEmpty()) {
            return emails;
        }
        return parseEnvRecipients(mailProperties.weeklyReportRecipients());
    }

    @Transactional
    public NotificationRecipientResponse create(CreateNotificationRecipientRequest request) {
        String email = request.email().trim().toLowerCase();
        if (recipientRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Recipient email is already configured");
        }

        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setEmail(email);
        recipient.setName(trimToNull(request.name()));
        recipient.setAlertEnabled(request.alertEnabled() == null || request.alertEnabled());
        recipient.setWeeklyReportEnabled(request.weeklyReportEnabled() == null || request.weeklyReportEnabled());
        recipient.setActive(true);

        return NotificationRecipientResponse.from(recipientRepository.save(recipient));
    }

    @Transactional
    public NotificationRecipientResponse update(Long id, UpdateNotificationRecipientRequest request) {
        NotificationRecipient recipient = getRecipient(id);

        if (request.name() != null) {
            recipient.setName(trimToNull(request.name()));
        }
        if (request.alertEnabled() != null) {
            recipient.setAlertEnabled(request.alertEnabled());
        }
        if (request.weeklyReportEnabled() != null) {
            recipient.setWeeklyReportEnabled(request.weeklyReportEnabled());
        }
        if (request.active() != null) {
            recipient.setActive(request.active());
        }

        return NotificationRecipientResponse.from(recipientRepository.save(recipient));
    }

    @Transactional
    public void delete(Long id) {
        if (!recipientRepository.existsById(id)) {
            throw new NotFoundException("Recipient not found");
        }
        recipientRepository.deleteById(id);
    }

    private NotificationRecipient getRecipient(Long id) {
        return recipientRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Recipient not found"));
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    static List<String> parseEnvRecipients(String value) {
        if (!StringUtils.hasText(value)) {
            return List.of();
        }
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .map(String::toLowerCase)
                .distinct()
                .toList();
    }
}
