package com.pos_system.core.services.notification;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pos_system.core.dtos.notification.NotificationResponse;
import com.pos_system.core.entities.Notification;
import com.pos_system.infrastructure.repositories.notification.INotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Notification service
 * 
 * @author TungNT
 * @since 28/03/2026
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
public class NotificationService {

    private static final String CACHE_LIST = "notifications:list";
    private static final Duration CACHE_TTL = Duration.ofMinutes(2);

    private final INotificationRepository notificationRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    /**
     * Phương thức lấy tất cả thông báo
     * 
     * @return List<NotificationResponse>
     */
    public List<NotificationResponse> getAll() {
        Object cached = redisTemplate.opsForValue().get(CACHE_LIST);
        // Lấy thông báo từ cache
        List<NotificationResponse> fromCache = listFromCache(cached);

        // Kiểm tra nếu có dữ liệu từ cache
        if (fromCache != null) {
            return fromCache;
        }
        // Lấy thông báo từ database
        List<NotificationResponse> list = notificationRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toResponse)
                .toList();
        // Lưu thông báo vào cache
        redisTemplate.opsForValue().set(CACHE_LIST, list, CACHE_TTL);
        return list;
    }

    /**
     * Phương thức xóa cache danh sách thông báo
     * 
     * @return void
     */
    public void evictNotificationsListCache() {
        redisTemplate.delete(CACHE_LIST);
    }

    /**
     * Phương thức chuyển đổi thông báo thành response
     * 
     * @param n Notification
     * @return NotificationResponse
     */
    private NotificationResponse toResponse(Notification n) {
        Long userId = n.getUser() != null ? n.getUser().getId() : null;
        return new NotificationResponse(
                n.getId(),
                n.getMessage(),
                n.getRead(),
                n.getCreatedAt(),
                userId);
    }

    /**
     * Phương thức tạo thông báo
     * 
     * @param message String
     * @return Notification
     */
    public Notification create(String message) {
        Notification n = new Notification();
        n.setMessage(message);
        n.setRead(false);
        n.setCreatedAt(LocalDateTime.now());
        Notification saved = notificationRepository.save(n);
        evictNotificationsListCache();
        return saved;
    }

    /**
     * Phương thức đánh dấu thông báo đã đọc
     * 
     * @param id
     */
    public void markAsRead(Long id) {
        Notification n = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        n.setRead(true);
        notificationRepository.save(n);
        evictNotificationsListCache();
    }

    /**
     * Phương thức lấy danh sách thông báo từ cache
     * 
     * @param cached Object
     * @return List<NotificationResponse>
     */
    private List<NotificationResponse> listFromCache(Object cached) {
        // Kiểm tra nếu cached là null
        if (cached == null) {
            return null;
        }
        // Kiểm tra nếu cached không phải là List
        if (!(cached instanceof List<?> list)) {
            return null;
        }
        // Kiểm tra nếu list là empty
        if (list.isEmpty()) {
            return List.of();
        }
        // Lấy phần tử đầu tiên của list
        Object first = list.get(0);
        // Kiểm tra nếu first là NotificationResponse
        if (first instanceof NotificationResponse nr) {
            return list.stream().map(NotificationResponse.class::cast).toList();
        }
        // Kiểm tra nếu first là Map
        if (first instanceof Map) {
            return list.stream()
                    .map(o -> objectMapper.convertValue(o, NotificationResponse.class))
                    .toList();
        }
        // Trả về null
        return null;
    }
}
