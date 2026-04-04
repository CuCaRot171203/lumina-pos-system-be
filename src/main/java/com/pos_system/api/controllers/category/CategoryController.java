package com.pos_system.api.controllers.category;

import com.pos_system.core.dtos.category.CategoryRequest;
import com.pos_system.core.entities.Category;
import com.pos_system.core.services.category.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for managing categories
 * 
 * @author TungNT
 * @version 1.0
 * @since 2026-03-27
 * @see Category
 * @see CategoryService
 * @see CategoryController
 * @see CategoryRequest
 */
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;

    /**
     * Get all categories
     * 
     * @return the list of categories
     */
    @GetMapping
    public List<Category> getAll() {
        return categoryService.findAll();
    }

    /**
     * Get a category by id
     * 
     * @param id the id of the category
     * @return the category
     */
    @GetMapping("/{id}")
    public Category getById(@PathVariable Long id) {
        return categoryService.findById(id);
    }

    /**
     * Create a new category
     * 
     * @param request the request body
     * @return the created category
     */
    @PostMapping
    public Category create(@Valid @RequestBody CategoryRequest request) {
        Category category = new Category();
        category.setName(request.getName());
        return categoryService.create(category);
    }

    /**
     * Update a category
     * 
     * @param id      the id of the category
     * @param request the request body
     * @return the updated category
     */
    @PutMapping("/{id}")
    public Category update(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        Category category = categoryService.findById(id);
        if (category == null) {
            return null;
        }

        category.setName(request.getName());
        return categoryService.update(id, category);
    }

    /**
     * Delete a category
     * 
     * @param id the id of the category
     */
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        categoryService.delete(id);
    }
}
