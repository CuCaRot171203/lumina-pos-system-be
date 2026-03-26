package com.pos_system.api.controllers.notification;

import com.pos_system.core.entities.Notification;
import com.pos_system.core.services.notification.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;

    @GetMapping
    public List<Notification> getAll() {
        return notificationService.getAll();
    }

    @PostMapping("/read/{id}")
    public String markAsRead(@PathVariable Long id) {

        notificationService.markAsRead(id);

        return "Marked as read";
    }
}
