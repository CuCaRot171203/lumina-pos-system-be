package com.pos_system.core.dtos.category;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * Request for creating a new category
 * 
 * @author TungNT
 * @version 1.0
 * @since 2026-03-27
 * @see Category
 * @see CategoryService
 * @see CategoryController
 * @see CategoryRepository
 * @see CategoryRepositoryImpl
 * @see CategoryRepositoryImplTest
 * @see CategoryRepositoryImplTest
 */
@Getter
@Setter
public class CategoryRequest {
    @NotBlank(message = "Category name is required")
    private String name;
}
