package com.pos_system.core.services.payos;

import com.pos_system.core.entities.Order;
import com.pos_system.core.entities.Payment;
import com.pos_system.core.enums.OrderStatus;
import com.pos_system.core.enums.PaymentStatus;
import com.pos_system.core.services.dashboard.DashboardService;
import com.pos_system.infrastructure.repositories.payments.IOrderRepository;
import com.pos_system.infrastructure.repositories.payments.IPaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Payment service
 * 
 * @author TungNT
 * @since 28/03/2026
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
public class PaymentService {
    private final IPaymentRepository paymentRepository;
    private final IOrderRepository orderRepository;
    private final PayOSService payOSService;
    private final DashboardService dashboardService;

    /**
     * Phương thức tạo thanh toán
     * 
     * @param orderId
     * @return String
     */
    public String create(Long orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        return payOSService.createPayment(orderId, payment.getAmount());
    }

    /**
     * Phương thức lấy thanh toán theo id đơn hàng
     * 
     * @param orderId
     * @return Payment
     */
    public Payment getByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
    }

    /**
     * Phương thức xử lý callback thanh toán
     * 
     * @param orderId
     * @param amount
     * @return void
     */
    public void handleCallback(Long orderId, double amount) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow();

        // Kiểm tra nếu số tiền không khớp
        if (Math.abs(payment.getAmount() - amount) > 0.01) {
            throw new RuntimeException("Amount mismatch");
        }

        // Đặt trạng thái thanh toán thành thành công
        payment.setStatus(PaymentStatus.SUCCESS);

        // Lưu thanh toán vào database
        paymentRepository.save(payment);

        // Lấy đơn hàng từ database
        Order order = orderRepository.findById(orderId)
                .orElseThrow();

        // Đặt trạng thái đơn hàng thành hoàn thành
        order.setStatus(OrderStatus.DONE);
        // Lưu đơn hàng vào database
        orderRepository.save(order);
        // Xóa cache dashboard
        dashboardService.evictDashboardCaches();
    }
}
