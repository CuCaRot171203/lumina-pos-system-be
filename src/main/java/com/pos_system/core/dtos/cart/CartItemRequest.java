package com.pos_system.core.dtos.cart;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CartItemRequest {
    private Long userId;
    private Long productId;
    private Integer quantity;
}
