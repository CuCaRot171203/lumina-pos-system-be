package com.pos_system.infrastructure.repositories.product;

import com.pos_system.core.entities.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IProductRepository extends JpaRepository<Product, Long> {
}
