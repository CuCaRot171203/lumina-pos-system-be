package com.pos_system.infrastructure.repositories.payments;

import com.pos_system.core.dtos.dashboard.TopProductDTO;
import com.pos_system.core.entities.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface IOrderItemRepository extends JpaRepository<OrderItem, Long> {
    @Query("""
        SELECT new com.pos_system.core.dtos.dashboard.TopProductDTO(
                        p.id, p.name, SUM(oi.quantity)
                    )
                    FROM OrderItem oi
                    JOIN oi.product p
                    GROUP BY p.id, p.name
                    ORDER BY SUM(oi.quantity) DESC
    """)
    List<TopProductDTO> getTopProducts();

    List<OrderItem> findByOrder_Id(Long orderId);
}
