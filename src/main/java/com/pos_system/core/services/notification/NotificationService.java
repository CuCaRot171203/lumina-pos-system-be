package com.pos_system.core.services.notification;

import com.pos_system.core.entities.Notification;
import com.pos_system.infrastructure.repositories.notification.INotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final INotificationRepository notificationRepository;

    public List<Notification> getAll() {
        return notificationRepository.findAllByOrderByCreatedAtDesc();
    }

    public Notification create(String message) {
        Notification n = new Notification();
        n.setMessage(message);
        n.setIsRead(false);
        n.setCreatedAt(LocalDateTime.now());

        return notificationRepository.save(n);
    }

    public void markAsRead(Long id) {
        Notification n = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        n.setIsRead(true);
        notificationRepository.save(n);
    }
}
