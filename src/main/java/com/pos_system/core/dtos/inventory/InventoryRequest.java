package com.pos_system.core.dtos.inventory;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InventoryRequest {
    private Long productId;
    private Integer quantity;
}
