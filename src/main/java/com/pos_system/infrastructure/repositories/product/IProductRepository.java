package com.pos_system.infrastructure.repositories.product;

import com.pos_system.core.entities.Product;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IProductRepository extends JpaRepository<Product, Long> {
    @EntityGraph(attributePaths = "category")
    List<Product> findAllBy();

    @EntityGraph(attributePaths = "category")
    Optional<Product> findOneById(Long id);
}
