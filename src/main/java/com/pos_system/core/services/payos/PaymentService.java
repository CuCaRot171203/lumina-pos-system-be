package com.pos_system.core.services.payos;

import com.pos_system.core.entities.Order;
import com.pos_system.core.entities.Payment;
import com.pos_system.core.enums.OrderStatus;
import com.pos_system.core.enums.PaymentStatus;
import com.pos_system.infrastructure.repositories.payments.IOrderRepository;
import com.pos_system.infrastructure.repositories.payments.IPaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final IPaymentRepository paymentRepository;
    private final IOrderRepository orderRepository;
    private final PayOSService payOSService;

    public String create(Long orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        return payOSService.createPayment(orderId, payment.getAmount());
    }

    public Payment getByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
    }

    public void handleCallback(Long orderId, double amount) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow();

        // protect duplicate
        if(payment.getStatus() == PaymentStatus.SUCCESS) return;

        // verify amount
        if(!payment.getAmount().equals(amount)){
            throw new RuntimeException("Amount mismatch");
        }

        payment.setStatus(PaymentStatus.SUCCESS);
        paymentRepository.save(payment);

        Order order = orderRepository.findById(orderId)
                .orElseThrow();

        order.setStatus(OrderStatus.DONE);
        orderRepository.save(order);
    }
}
