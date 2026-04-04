package com.pos_system.api.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {

    /**
     * Create a new Redis connection factory
     * 
     * @return Redis connection factory
     */
    @Bean
    public RedisConnectionFactory redisConnectionFactory() {
        return new LettuceConnectionFactory();
    }

    /**
     * Create a new Redis template
     * 
     * @param factory      Redis connection factory
     * @param objectMapper Object mapper
     * @return Redis template
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(
            RedisConnectionFactory factory,
            ObjectMapper objectMapper) {

        // Create a new Redis template
        RedisTemplate<String, Object> template = new RedisTemplate<>();

        // Set the connection factory
        template.setConnectionFactory(factory);

        // Create a new string serializer
        StringRedisSerializer stringSerializer = new StringRedisSerializer();

        // Create a new JSON serializer
        GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer(objectMapper);

        // Set the key and hash key serializer
        template.setKeySerializer(stringSerializer);
        template.setHashKeySerializer(stringSerializer);
        // Set the value and hash value serializer
        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);
        template.afterPropertiesSet();
        return template;
    }
}
