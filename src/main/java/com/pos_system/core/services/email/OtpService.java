package com.pos_system.core.services.email;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class OtpService {
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String PREFIX = "otp";

    /**
     * SETTING EMAIL OTP FOR 5 MINS DURATION
     * @param email
     * @param otp
     */
    public void saveOtp(String email, String otp){
        redisTemplate.opsForValue().set(
                PREFIX + email,
                otp,
                Duration.ofMinutes(5)
        );
    }

    /**
     * Method get otp
     * @param email - email of otp
     * @return otp
     */
    public String getOtp(String email) {
        Object otp = redisTemplate.opsForValue().get(PREFIX + email);
        return otp != null ? otp.toString() : null;
    }

    public void deleteOtp(String email) {
        redisTemplate.delete(PREFIX + email);
    }
}
