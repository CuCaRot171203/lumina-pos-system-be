package com.pos_system.infrastructure.repositories.category;

import com.pos_system.core.entities.Category;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *  Categories Repository
 */
public interface ICategoryRepository extends JpaRepository<Category, Long> {
}
