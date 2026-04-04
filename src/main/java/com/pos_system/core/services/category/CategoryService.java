package com.pos_system.core.services.category;

import com.pos_system.core.entities.Category;
import com.pos_system.core.services.BaseServiceImpl;
import com.pos_system.infrastructure.repositories.category.ICategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

/**
 * Service for managing categories
 * 
 * @author TungNT
 * @version 1.0
 * @since 2026-03-27
 */
@Service
@RequiredArgsConstructor
public class CategoryService extends BaseServiceImpl<Category, Long> {
    private final ICategoryRepository categoryRepository;

    /**
     * Get the repository for the category entity
     * 
     * @return the repository for the category entity
     */
    @Override
    protected JpaRepository<Category, Long> getRepository() {
        return categoryRepository;
    }
}
