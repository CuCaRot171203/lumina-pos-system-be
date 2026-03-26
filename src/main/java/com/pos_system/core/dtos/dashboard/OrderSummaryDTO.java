package com.pos_system.core.dtos.dashboard;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class OrderSummaryDTO {
    private Long totalOrders;
    private Long completedOrders;
    private Long cancelledOrders;
}
