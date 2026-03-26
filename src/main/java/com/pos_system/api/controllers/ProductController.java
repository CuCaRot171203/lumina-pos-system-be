package com.pos_system.api.controllers;

import com.pos_system.core.entities.Product;
import com.pos_system.core.services.products.ProductService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
public class ProductController extends BaseController<Product, Long>{
    public ProductController(ProductService service){
        super(service);
    }
}
