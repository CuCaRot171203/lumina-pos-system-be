package com.pos_system.core.services.customer;

import com.pos_system.core.entities.Customer;
import com.pos_system.core.services.BaseServiceImpl;
import com.pos_system.infrastructure.repositories.customer.ICustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomerService extends BaseServiceImpl<Customer, Long> {
    private final ICustomerRepository customerRepository;

    @Override
    protected JpaRepository<Customer, Long> getRepository() {
        return customerRepository;
    }
}
