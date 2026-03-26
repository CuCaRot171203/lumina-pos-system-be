package com.pos_system.infrastructure.repositories.customer;

import com.pos_system.core.entities.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ICustomerRepository extends JpaRepository<Customer, Long> {
}
