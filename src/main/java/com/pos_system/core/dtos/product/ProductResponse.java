package com.pos_system.core.dtos.product;

/**
 * DTO trả về cho API sản phẩm; dùng record để Jackson + Redis (JSON)
 * deserialize ổn định.
 * 
 * @author TungNT
 * @since 28/03/2026
 * @version 1.0
 */
public record ProductResponse(
                Long id,
                String name,
                Double price,
                Integer quantity,
                Integer status,
                String productUrl,
                Long categoryId,
                String categoryName) {
}
