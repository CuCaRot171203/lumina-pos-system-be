package com.pos_system.api.controllers.payment;

import com.pos_system.core.entities.Payment;
import com.pos_system.core.services.payos.PayOSService;
import com.pos_system.core.services.payos.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;
    private final PayOSService payOSService;

    @PostMapping("/create")
    public String create(@RequestParam Long orderId) {
        return paymentService.create(orderId);
    }

    @GetMapping("/{orderId}")
    public Payment get(@PathVariable Long orderId) {
        return paymentService.getByOrderId(orderId);
    }

    @PostMapping("/callback")
    public String callback(@RequestBody Map<String, Object> payload) {
        // VERIFY SIGNATURE
        if(!payOSService.verifySignatruer(payload)) {
            throw new RuntimeException("Invalid signature");
        }

        Long orderId = Long.valueOf(payload.get("orderCode").toString());
        String status = payload.get("status").toString();
        double amount = Double.parseDouble(payload.get("amount").toString());

        if(!"PAID".equals(status)) {
            return "IGNORED";
        }

        paymentService.handleCallback(orderId, amount);
        return "OK";
    }
}
