package com.pos_system.infrastructure.repositories.notification;

import com.pos_system.core.entities.Notification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Notification repository
 * 
 * @author TungNT
 * @since 28/03/2026
 * @version 1.0
 */
public interface INotificationRepository extends JpaRepository<Notification, Long> {

    /**
     * Phương thức lấy danh sách thông báo
     * 
     * @return List<Notification>
     */
    @EntityGraph(attributePaths = "user")
    List<Notification> findAllByOrderByCreatedAtDesc();
}
