package com.pos_system.api.controllers.notification;

import com.pos_system.core.dtos.notification.NotificationResponse;
import com.pos_system.core.services.notification.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Notification controller
 * 
 * @author TungNT
 * @since 28/03/2026
 * @version 1.0
 */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;

    /**
     * Phương thức lấy danh sách thông báo
     * 
     * @return List<NotificationResponse>
     */
    @GetMapping
    public List<NotificationResponse> getAll() {
        return notificationService.getAll();
    }

    /**
     * Phương thức đánh dấu thông báo đã đọc
     * 
     * @param id Long
     * @return String
     */
    @PostMapping("/read/{id}")
    public String markAsRead(@PathVariable Long id) {
        // Đánh dấu thông báo đã đọc
        notificationService.markAsRead(id);
        // Trả về thông báo
        return "Marked as read";
    }
}
