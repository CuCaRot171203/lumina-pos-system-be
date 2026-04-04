package com.pos_system.core.messages;

import com.pos_system.core.entities.InventoryLog;
import com.pos_system.core.entities.Notification;
import com.pos_system.core.entities.OrderItem;
import com.pos_system.core.entities.Product;
import com.pos_system.infrastructure.repositories.inventory.IInventoryLogRepository;
import com.pos_system.core.services.notification.NotificationService;
import com.pos_system.infrastructure.repositories.notification.INotificationRepository;
import com.pos_system.infrastructure.repositories.payments.IOrderItemRepository;
import com.pos_system.infrastructure.repositories.product.IProductRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Order consumer
 * 
 * @author TungNT
 * @since 28/03/2026
 * @version 1.0
 */
@Component
@RequiredArgsConstructor
public class OrderConsumer {
    private final IOrderItemRepository orderItemRepository;
    private final IProductRepository productRepository;
    private final IInventoryLogRepository inventoryLogRepository;
    private final INotificationRepository notificationRepository;
    private final NotificationService notificationService;

    /**
     * Phương thức xử lý đơn hàng đã tạo
     * 
     * @param message OrderMessage
     * @return void
     */
    
    @Transactional
    @RabbitListener(queues = "order.created.queue")
    public void handleOrderCreated(OrderMessage message) {
        Long orderId = message.getOrderId();

        // 1. lấy order items
        List<OrderItem> items = orderItemRepository.findByOrder_Id(orderId);

        for (OrderItem item : items) {
            // Cập nhật số lượng sản phẩm
            Product product = item.getProduct();

            // Cập nhật số lượng sản phẩm trong kho
            product.setQuantity(product.getQuantity() - item.getQuantity());
            productRepository.save(product);

            // Lưu log số lượng sản phẩm trong kho
            InventoryLog log = new InventoryLog();
            log.setProduct(product);
            log.setChangeQuantity(-item.getQuantity());
            log.setType("EXPORT");
            log.setCreatedAt(LocalDateTime.now());

            inventoryLogRepository.save(log);
        }

        // Tạo thông báo
        Notification notification = new Notification();
        notification.setMessage("Order #" + orderId +" has been created");
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());

        // Lưu thông báo vào database
        notificationRepository.save(notification);
        // Xóa cache danh sách thông báo
        notificationService.evictNotificationsListCache();
    }
}
