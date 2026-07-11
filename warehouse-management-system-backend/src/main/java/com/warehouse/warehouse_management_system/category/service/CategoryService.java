package com.warehouse.warehouse_management_system.category.service;

import com.warehouse.warehouse_management_system.category.dto.CategoryRequest;
import com.warehouse.warehouse_management_system.category.dto.CategoryResponse;

import java.util.List;

public interface CategoryService {
    CategoryResponse createCategory(CategoryRequest categoryRequest);
    CategoryResponse getCategoryById(Long id);
    List<CategoryResponse> getAllCategories();
    CategoryResponse updateCategory(Long id, CategoryRequest categoryRequest);
    void deleteCategory(Long id);
}
