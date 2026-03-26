package com.pos_system.api.controllers.customer;

import com.pos_system.api.controllers.BaseController;
import com.pos_system.core.entities.Customer;
import com.pos_system.core.services.customer.CustomerService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers")
public class CustomerController extends BaseController<Customer, Long> {
    public CustomerController(CustomerService service){
        super(service);
    }
}
