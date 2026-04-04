package com.pos_system.core.services.order;

import com.pos_system.core.entities.*;
import com.pos_system.core.enums.OrderStatus;
import com.pos_system.core.enums.PaymentStatus;
import com.pos_system.core.messages.OrderMessage;
import com.pos_system.core.messages.OrderProducer;
import com.pos_system.core.services.dashboard.DashboardService;
import com.pos_system.infrastructure.repositories.payments.IOrderItemRepository;
import com.pos_system.infrastructure.repositories.payments.IOrderRepository;
import com.pos_system.infrastructure.repositories.payments.IPaymentRepository;
import com.pos_system.infrastructure.repositories.product.IProductRepository;
import com.pos_system.infrastructure.repositories.user.IUserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Order service
 * 
 * @author TungNT
 * @since 28/03/2026
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
public class OrderService {
    private final IOrderRepository orderRepository;
    private final IOrderItemRepository orderItemRepository;
    private final IPaymentRepository paymentRepository;
    private final IProductRepository productRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final OrderProducer orderProducer;
    private final IUserRepository userRepository;
    private final DashboardService dashboardService;

    /**
     * Phương thức checkout
     * 
     * @param userId
     * @return Order
     */
    @Transactional
    public Order checkout(Long userId) {
        String key = "cart:" + userId;

        // Lấy giỏ hàng từ Redis
        Map<Object, Object> cart = redisTemplate.opsForHash().entries(key);

        // Kiểm tra nếu giỏ hàng là empty
        if (cart.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        // Tính tổng tiền
        double total = 0;

        // Kiểm tra hàng có đủ trong kho không
        for (Map.Entry<Object, Object> entry : cart.entrySet()) {
            Long productId = Long.valueOf(entry.getKey().toString());
            int qty = Integer.parseInt(entry.getValue().toString());

            // Lấy sản phẩm từ database
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            // Kiểm tra nếu sản phẩm không đủ trong kho
            if (product.getQuantity() < qty) {
                throw new RuntimeException("Out of stock");
            }
            // Tính tổng tiền
            total += product.getPrice() * qty;
        }

        // Lấy người dùng từ database
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Tạo đơn hàng
        Order order = new Order();
        order.setUser(user);
        order.setTotalPrice(total);
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());

        order = orderRepository.save(order);

        // Tạo đơn hàng chi tiết
        for (Map.Entry<Object, Object> entry : cart.entrySet()) {
            Long productId = Long.valueOf(entry.getKey().toString());
            int qty = Integer.parseInt(entry.getValue().toString());

            Product product = productRepository.findById(productId).get();

            // Tạo đơn hàng chi tiết
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(product);
            item.setQuantity(qty);
            item.setPrice(product.getPrice());
            item.setProductName(product.getName());

            // Lưu đơn hàng chi tiết vào database
            orderItemRepository.save(item);

        }

        // Tạo thanh toán
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(total);
        payment.setMethod("CASH");
        payment.setStatus(PaymentStatus.PENDING);

        paymentRepository.save(payment);

        // Gửi message đến queue
        orderProducer.sendOrderCreated(
                new OrderMessage(order.getId(), userId));

        // Xóa giỏ hàng từ Redis
        redisTemplate.delete(key);

        // Xóa cache dashboard
        dashboardService.evictDashboardCaches();

        return order;
    }

    /**
     * Phương thức lấy tất cả đơn hàng
     * 
     * @return List<Order>
     */
    public List<Order> getAll() {
        return orderRepository.findAll();
    }

    /**
     * Phương thức lấy đơn hàng theo id
     * 
     * @param id
     * @return Order
     */
    public Order getById(Long id) {
        return orderRepository.findById(id).orElse(null);
    }

    /**
     * Phương thức hủy đơn hàng
     * 
     * @param id
     * @return Order
     */
    public Order cancel(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // Đặt trạng thái đơn hàng thành hủy
        order.setStatus(OrderStatus.CANCELLED);

        // Lưu đơn hàng vào database
        Order saved = orderRepository.save(order);
        dashboardService.evictDashboardCaches();
        return saved;
    }
}
