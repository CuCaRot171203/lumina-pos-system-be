package com.pos_system.core.messages;

import com.pos_system.core.entities.InventoryLog;
import com.pos_system.core.entities.Notification;
import com.pos_system.core.entities.OrderItem;
import com.pos_system.core.entities.Product;
import com.pos_system.infrastructure.repositories.inventory.IInventoryLogRepository;
import com.pos_system.infrastructure.repositories.notification.INotificationRepository;
import com.pos_system.infrastructure.repositories.payments.IOrderItemRepository;
import com.pos_system.infrastructure.repositories.product.IProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class OrderConsumer {
    private final IOrderItemRepository orderItemRepository;
    private final IProductRepository productRepository;
    private final IInventoryLogRepository inventoryLogRepository;
    private final INotificationRepository notificationRepository;

    @RabbitListener(queues = "order.created.queue")
    public void handleOrderCreated(OrderMessage message) {
        Long orderId = message.getOrderId();

        // 1. lấy order items
        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);

        for (OrderItem item : items) {
            // UPDATE STOCK
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow();

            product.setQuantity(product.getQuantity() - item.getQuantity());
            productRepository.save(product);

            // LOG INVENTORY
            InventoryLog log = new InventoryLog();
            log.setProductId(product.getId());
            log.setChangeQuantity(-item.getQuantity());
            log.setType("EXPORT");
            log.setCreatedAt(LocalDateTime.now());

            inventoryLogRepository.save(log);
        }

        // NOTIFICATION
        Notification notification = new Notification();
        notification.setMessage("Order #" + orderId +" has been created");
        notification.setIsRead(false);
        notification.setCreatedAt(LocalDateTime.now());

        notificationRepository.save(notification);
    }
}
