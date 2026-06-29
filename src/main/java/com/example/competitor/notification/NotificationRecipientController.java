package com.example.competitor.notification;

import com.example.competitor.notification.dto.CreateNotificationRecipientRequest;
import com.example.competitor.notification.dto.NotificationRecipientResponse;
import com.example.competitor.notification.dto.UpdateNotificationRecipientRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/recipients")
public class NotificationRecipientController {

    private final NotificationRecipientService recipientService;

    public NotificationRecipientController(NotificationRecipientService recipientService) {
        this.recipientService = recipientService;
    }

    @GetMapping
    public List<NotificationRecipientResponse> listRecipients() {
        return recipientService.listAll();
    }

    @PostMapping
    public NotificationRecipientResponse createRecipient(@Valid @RequestBody CreateNotificationRecipientRequest request) {
        return recipientService.create(request);
    }

    @PutMapping("/{id}")
    public NotificationRecipientResponse updateRecipient(
            @PathVariable Long id,
            @Valid @RequestBody UpdateNotificationRecipientRequest request
    ) {
        return recipientService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void deleteRecipient(@PathVariable Long id) {
        recipientService.delete(id);
    }
}
