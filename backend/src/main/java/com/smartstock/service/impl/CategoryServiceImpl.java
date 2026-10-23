package com.smartstock.service.impl;

import com.smartstock.dto.request.CategoryRequest;
import com.smartstock.dto.response.CategoryDto;
import com.smartstock.entity.Category;
import com.smartstock.exception.DuplicateResourceException;
import com.smartstock.exception.ResourceNotFoundException;
import com.smartstock.mapper.EntityMapper;
import com.smartstock.repository.CategoryRepository;
import com.smartstock.repository.ProductRepository;
import com.smartstock.service.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@SuppressWarnings("null")
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final EntityMapper entityMapper;

    public CategoryServiceImpl(CategoryRepository categoryRepository, ProductRepository productRepository, EntityMapper entityMapper) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.entityMapper = entityMapper;
    }

    @Override
    @Transactional
    public CategoryDto createCategory(CategoryRequest request) {
        if (categoryRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("Category", "name", request.getName());
        }

        Category category = Category.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();

        Category savedCategory = categoryRepository.save(category);
        return entityMapper.toCategoryDto(savedCategory, 0);
    }

    @Override
    @Transactional
    public CategoryDto updateCategory(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));

        if (!category.getName().equalsIgnoreCase(request.getName()) && categoryRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("Category", "name", request.getName());
        }

        category.setName(request.getName());
        category.setDescription(request.getDescription());

        Category updatedCategory = categoryRepository.save(category);
        long count = productRepository.findByCategoryId(id).size();
        return entityMapper.toCategoryDto(updatedCategory, count);
    }

    @Override
    public CategoryDto getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
        long count = productRepository.findByCategoryId(id).size();
        return entityMapper.toCategoryDto(category, count);
    }

    @Override
    public List<CategoryDto> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(cat -> {
                    long count = productRepository.findByCategoryId(cat.getId()).size();
                    return entityMapper.toCategoryDto(cat, count);
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<CategoryDto> searchCategories(String query) {
        if (!StringUtils.hasText(query)) {
            return getAllCategories();
        }
        return categoryRepository.searchCategories(query).stream()
                .map(cat -> {
                    long count = productRepository.findByCategoryId(cat.getId()).size();
                    return entityMapper.toCategoryDto(cat, count);
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
        categoryRepository.delete(category);
    }
}
