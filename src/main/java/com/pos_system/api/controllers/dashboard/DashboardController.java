package com.pos_system.api.controllers.dashboard;

import com.pos_system.core.dtos.dashboard.OrderSummaryDTO;
import com.pos_system.core.dtos.dashboard.RevenueDTO;
import com.pos_system.core.dtos.dashboard.TopProductDTO;
import com.pos_system.core.services.dashboard.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    private final DashboardService dashboardService;

    @GetMapping("/revenue")
    public RevenueDTO revenue() {
        return dashboardService.getRevenue();
    }

    @GetMapping("/top-products")
    public List<TopProductDTO> topProducts() {
        return dashboardService.getTopProducts();
    }

    @GetMapping("/orders-summary")
    public OrderSummaryDTO summary() {
        return dashboardService.getOrderSummary();
    }
}
