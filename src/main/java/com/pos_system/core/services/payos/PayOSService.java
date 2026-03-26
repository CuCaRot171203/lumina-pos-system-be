package com.pos_system.core.services.payos;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.*;

@Service
@RequiredArgsConstructor
public class PayOSService {
    @Value("${payos.client-id}")
    private String clientId;

    @Value("${payos.api-key}")
    private String apiKey;

    @Value("${payos.checksum-key}")
    private String checksumKey;

    @Value("${payos.base-url}")
    private String baseUrl;

    private final RestTemplate restTemplate;

    public String createPayment(Long orderId, double amount) {
        String url = baseUrl + "/v2/payment-requests";

        Map<String, Object> body = new HashMap<>();
        body.put("orderCode", orderId);
        body.put("amount", (int) amount);
        body.put("description", "Thanh toán đơn " + orderId);
        body.put("returnUrl", "http://localhost:3000/success");
        body.put("cancelUrl", "http://localhost:3000/cancel");

        org.springframework.http.HttpHeaders headers = new HttpHeaders();
        headers.set("x-client-id", clientId);
        headers.set("x-api-key", apiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        ResponseEntity<Map> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                request,
                Map.class
        );

        Map<String, Object> data = (Map<String, Object>) response.getBody().get("data");

        return data.get("checkoutUrl").toString();
    }

    public boolean verifySignatruer(Map<String, Object> payload) {
        try {
            String receivedSignature = payload.get("signature").toString();

            payload.remove("signature");

            String data = buildRawData(payload);

            String generated = hmacSHA256(data, checksumKey);

            return generated.equals(receivedSignature);
        } catch (Exception ex) {
            return false;
        }
    }

    private String buildRawData(Map<String, Object> payload) {
        List<String> keys = new ArrayList<>(payload.keySet());
        Collections.sort(keys);

        StringBuilder raw = new StringBuilder();

        for(String key: keys) {
            raw.append(key).append("=").append(payload.get(key)).append("&");
        }

        raw.deleteCharAt(raw.length() - 1);

        return raw.toString();
    }

    private String hmacSHA256(String data, String key) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key.getBytes(), "HmacSHA256"));

        byte[] raw = mac.doFinal(data.getBytes());

        StringBuilder hex = new StringBuilder();

        for(byte b: raw) {
            hex.append(String.format("%02x", b));
        }

        return hex.toString();
    }
}
