package com.pos_system.core.dtos.notification;

import java.time.LocalDateTime;

/**
 * Notification response
 * 
 * @author TungNT
 * @since 28/03/2026
 * @version 1.0
 */
public record NotificationResponse(
                /**
                 * Id
                 */
                Long id,
                /**
                 * Message
                 */
                String message,
                /**
                 * Read
                 */
                Boolean read,
                /**
                 * Created at
                 */
                LocalDateTime createdAt,
                /**
                 * User id
                 */
                Long userId) {
}
