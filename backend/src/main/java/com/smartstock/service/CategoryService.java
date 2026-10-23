package com.smartstock.service;

import com.smartstock.dto.request.CategoryRequest;
import com.smartstock.dto.response.CategoryDto;

import java.util.List;

public interface CategoryService {
    CategoryDto createCategory(CategoryRequest request);
    CategoryDto updateCategory(Long id, CategoryRequest request);
    CategoryDto getCategoryById(Long id);
    List<CategoryDto> getAllCategories();
    List<CategoryDto> searchCategories(String query);
    void deleteCategory(Long id);
}
