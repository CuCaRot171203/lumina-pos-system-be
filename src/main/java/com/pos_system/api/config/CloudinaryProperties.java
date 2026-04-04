package com.pos_system.api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Cloudinary properties
 * 
 * @author TungNT
 * @since 28/03/2026
 * @version 1.0
 */
@ConfigurationProperties(prefix = "cloudinary")
public record CloudinaryProperties(
                String cloudName,
                String apiKey,
                String apiSecret) {
}
