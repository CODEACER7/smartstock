package com.smartstock.service.impl;

import com.smartstock.dto.response.ProductDto;
import com.smartstock.dto.response.ReorderSuggestionDto;
import com.smartstock.entity.Product;
import com.smartstock.mapper.EntityMapper;
import com.smartstock.repository.ProductRepository;
import com.smartstock.service.AlertService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AlertServiceImpl implements AlertService {

    private final ProductRepository productRepository;
    private final EntityMapper entityMapper;

    public AlertServiceImpl(ProductRepository productRepository, EntityMapper entityMapper) {
        this.productRepository = productRepository;
        this.entityMapper = entityMapper;
    }

    @Override
    public List<ProductDto> getLowStockAlerts() {
        return productRepository.findLowStockProducts().stream()
                .map(entityMapper::toProductDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductDto> getOutOfStockAlerts() {
        return productRepository.findOutOfStockProducts().stream()
                .map(entityMapper::toProductDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ReorderSuggestionDto> getReorderSuggestions() {
        List<Product> productsToReorder = new ArrayList<>();
        productsToReorder.addAll(productRepository.findLowStockProducts());
        productsToReorder.addAll(productRepository.findOutOfStockProducts());

        return productsToReorder.stream()
                .map(product -> {
                    int suggestedQty = product.reorderQty();
                    BigDecimal cost = product.getCostPrice().multiply(BigDecimal.valueOf(suggestedQty));
                    return ReorderSuggestionDto.builder()
                            .product(entityMapper.toProductDto(product))
                            .currentStock(product.getStockQuantity())
                            .reorderLevel(product.getReorderLevel())
                            .suggestedReorderQty(suggestedQty)
                            .estimatedCost(cost)
                            .build();
                })
                .collect(Collectors.toList());
    }
}
