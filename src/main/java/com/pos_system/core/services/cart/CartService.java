package com.pos_system.core.services.cart;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class CartService {
    private final RedisTemplate<String, Object> redisTemplate;

    private String getKey(Long userId) {
        return "cart:" + userId;
    }

    /**
     * Method Lấy giỏ hàng
     * @param userId
     * @return
     */
    public Map<Object, Object> getCart(Long userId) {
        return redisTemplate.opsForHash().entries(getKey(userId));
    }

    public void add(Long userId, Long productId, Integer quantity){
        String key = getKey(userId);

        Object current = redisTemplate.opsForHash().get(key, productId);

        int newQty = quantity;

        if(current != null) {
            newQty += Integer.parseInt(current.toString());
        }

        redisTemplate.opsForHash().put(key, productId, newQty);
    }

    public void update(Long userId, Long productId, Integer quantity) {
        redisTemplate.opsForHash().put(getKey(userId), productId, quantity);
    }

    public void remove(Long userId, Long productId) {
        redisTemplate.opsForHash().delete(getKey(userId), productId);
    }

    public void clear(Long userId) {
        redisTemplate.delete(getKey(userId));
    }
}
