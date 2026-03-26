package com.pos_system.core.dtos.dashboard;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TopProductDTO {
    private Long productId;
    private String productName;
    private Long totalSold;
}
