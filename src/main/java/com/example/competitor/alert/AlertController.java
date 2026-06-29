package com.example.competitor.alert;

import com.example.competitor.alert.dto.AlertSummaryResponse;
import com.example.competitor.alert.dto.UnreadAlertCountResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping
    public Page<AlertSummaryResponse> listAlerts(
            @RequestParam(defaultValue = "ALL") AlertFilter status,
            @RequestParam(required = false) Long competitorId,
            Pageable pageable
    ) {
        return alertService.listAlerts(status, competitorId, pageable);
    }

    @GetMapping("/unread-count")
    public UnreadAlertCountResponse getUnreadCount() {
        return alertService.getUnreadCount();
    }

    @GetMapping("/recent")
    public List<AlertSummaryResponse> getRecentUnread(
            @RequestParam(defaultValue = "10") int limit
    ) {
        return alertService.getRecentUnread(limit);
    }

    @PatchMapping("/{id}/read")
    public AlertSummaryResponse markAsRead(@PathVariable Long id) {
        return alertService.markAsRead(id);
    }

    @PatchMapping("/{id}/dismiss")
    public AlertSummaryResponse markAsDismissed(@PathVariable Long id) {
        return alertService.markAsDismissed(id);
    }

    @PatchMapping("/read-all")
    public void markAllAsRead() {
        alertService.markAllAsRead();
    }
}
