package com.pos_system.core.dtos.dashboard;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Order summary DTO
 * 
 * @author TungNT
 * @since 28/03/2026
 * @version 1.0
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderSummaryDTO {
    private Long totalOrders;
    private Long completedOrders;
    private Long cancelledOrders;
}
