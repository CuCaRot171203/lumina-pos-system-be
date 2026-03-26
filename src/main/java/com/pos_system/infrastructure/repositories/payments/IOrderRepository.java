package com.pos_system.infrastructure.repositories.payments;

import com.pos_system.core.entities.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface IOrderRepository extends JpaRepository<Order, Long> {

    @Query("SELECT SUM(o.totalPrice) FROM Order o WHERE o.status = 'DONE'")
    Double getTotalRevenue();

    @Query("SELECT COUNT(o) FROM Order o")
    Long countTotalOrders();

    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = 'DONE'")
    Long countDoneOrders();

    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = 'CANCELLED'")
    Long countCancelledOrders();
}
