package com.pos_system.core.services.dashboard;

import com.pos_system.core.dtos.dashboard.OrderSummaryDTO;
import com.pos_system.core.dtos.dashboard.RevenueDTO;
import com.pos_system.core.dtos.dashboard.TopProductDTO;
import com.pos_system.infrastructure.repositories.payments.IOrderItemRepository;
import com.pos_system.infrastructure.repositories.payments.IOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {
    private final IOrderRepository orderRepository;
    private final IOrderItemRepository orderItemRepository;

    public RevenueDTO getRevenue() {
        Double revenue = orderRepository.getTotalRevenue();
        return new RevenueDTO(revenue != null ? revenue : 0);
    }

    public List<TopProductDTO> getTopProducts() {
        return orderItemRepository.getTopProducts();
    }

    public OrderSummaryDTO getOrderSummary() {
        Long total = orderRepository.countTotalOrders();
        Long done = orderRepository.countDoneOrders();
        Long cancel = orderRepository.countCancelledOrders();

        return new OrderSummaryDTO(total, done, cancel);
    }
}
