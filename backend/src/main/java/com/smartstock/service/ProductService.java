package com.smartstock.service;

import com.smartstock.dto.request.ProductRequest;
import com.smartstock.dto.response.ProductDto;

import java.util.List;

public interface ProductService {
    ProductDto createProduct(ProductRequest request);
    ProductDto updateProduct(Long id, ProductRequest request);
    ProductDto getProductById(Long id);
    ProductDto getProductBySku(String sku);
    List<ProductDto> getAllProducts();
    List<ProductDto> searchAndFilterProducts(String query, Long categoryId, Long supplierId);
    List<ProductDto> getLowStockProducts();
    List<ProductDto> getOutOfStockProducts();
    void deleteProduct(Long id);
}
