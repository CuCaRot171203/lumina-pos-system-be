package com.pos_system.core.services.email;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class LoginAttemptService {
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String PREFIX = "login_attempt:";
    private static final int MAX_ATTEMPT = 5;
    private static final Duration BLOCK_DURATION = Duration.ofMinutes(5);

    private String buildKey(String username){
        return PREFIX + username;
    }

    /**
     * Increase failed login attempts
     * @param username
     */
    public void loginFailed(String username) {
        String key = buildKey(username);

        Integer attempts = (Integer) redisTemplate.opsForValue().get(key);

        if(attempts == null) {
            redisTemplate.opsForValue().set(key, 1, BLOCK_DURATION);
        } else {
            redisTemplate.opsForValue().increment(key);
        }
    }

    /**
     * Reset login attempts after successful login
     * @param username
     */
    public void loginSuccess(String username) {
        redisTemplate.delete(buildKey(username));
    }

    /**
     * Check if user is blocked due too many failed attempts
     * @param username
     * @return
     */
    public boolean isBlocked(String username) {
        Integer attempts = (Integer) redisTemplate.opsForValue().get(buildKey(username));
        return attempts != null && attempts >= MAX_ATTEMPT;
    }
}
