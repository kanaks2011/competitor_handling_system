package com.example.competitor.notification;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NotificationRecipientRepository extends JpaRepository<NotificationRecipient, Long> {

    Optional<NotificationRecipient> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    List<NotificationRecipient> findAllByOrderByEmailAsc();

    List<NotificationRecipient> findByActiveTrueAndAlertEnabledTrueOrderByEmailAsc();

    List<NotificationRecipient> findByActiveTrueAndWeeklyReportEnabledTrueOrderByEmailAsc();
}
