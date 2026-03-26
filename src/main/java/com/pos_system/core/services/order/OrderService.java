package com.pos_system.core.services.order;

import com.pos_system.core.entities.Order;
import com.pos_system.core.entities.OrderItem;
import com.pos_system.core.entities.Payment;
import com.pos_system.core.entities.Product;
import com.pos_system.core.enums.OrderStatus;
import com.pos_system.core.enums.PaymentStatus;
import com.pos_system.core.messages.OrderMessage;
import com.pos_system.core.messages.OrderProducer;
import com.pos_system.infrastructure.repositories.payments.IOrderItemRepository;
import com.pos_system.infrastructure.repositories.payments.IOrderRepository;
import com.pos_system.infrastructure.repositories.payments.IPaymentRepository;
import com.pos_system.infrastructure.repositories.product.IProductRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final IOrderRepository orderRepository;
    private final IOrderItemRepository orderItemRepository;
    private final IPaymentRepository paymentRepository;
    private final IProductRepository productRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final OrderProducer orderProducer;

    @Transactional
    public Order checkout(Long userId) {
        String key = "cart:" +userId;

        // Get cart to Redis
        Map<Object, Object> cart = redisTemplate.opsForHash().entries(key);

        if(cart.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        double total = 0;

        // Validate stock
        for(Map.Entry<Object, Object> entry : cart.entrySet()) {
            Long productId = Long.valueOf(entry.getKey().toString());
            int qty = Integer.parseInt(entry.getValue().toString());

            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            if(product.getQuantity() < qty) {
                throw new RuntimeException("Out of stock");
            }

            total += product.getPrice() * qty;
        }

        // 3. Create order
        Order order = new Order();
        order.setUserId(userId);
        order.setTotalPrice(total);
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());

        order = orderRepository.save(order);

        // 4. Create order items
        for(Map.Entry<Object, Object> entry : cart.entrySet()) {
            Long productId = Long.valueOf(entry.getKey().toString());
            int qty = Integer.parseInt(entry.getValue().toString());

            Product product = productRepository.findById(productId).get();

            OrderItem item = new OrderItem();
            item.setOrderId(order.getId());
            item.setProductId(productId);
            item.setQuantity(qty);
            item.setPrice(product.getPrice());

            orderItemRepository.save(item);

        }

        // 5. PAYMENT
        Payment payment = new Payment();
        payment.setOrderId(order.getId());
        payment.setAmount(total);
        payment.setMethod("CASH");
        payment.setStatus(PaymentStatus.PENDING);

        paymentRepository.save(payment);

        orderProducer.sendOrderCreated(
                new OrderMessage(order.getId(), userId)
        );

        // CLEAR CART
        redisTemplate.delete(key);

        return order;
    }

    public List<Order> getAll() {
        return orderRepository.findAll();
    }

    public Order getById(Long id) {
        return orderRepository.findById(id).orElse(null);
    }

    public Order cancel(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setStatus(OrderStatus.valueOf("CANCELLED"));

        return orderRepository.save(order);
    }
}
