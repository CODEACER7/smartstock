package com.smartstock.service;

import com.smartstock.dto.request.ProductRequest;
import com.smartstock.dto.response.ProductDto;
import com.smartstock.entity.Category;
import com.smartstock.entity.Product;
import com.smartstock.entity.Supplier;
import com.smartstock.exception.DuplicateResourceException;
import com.smartstock.mapper.EntityMapper;
import com.smartstock.repository.CategoryRepository;
import com.smartstock.repository.ProductRepository;
import com.smartstock.repository.SupplierRepository;
import com.smartstock.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings("null")
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private SupplierRepository supplierRepository;

    private EntityMapper entityMapper;
    private ProductServiceImpl productService;

    private ProductRequest productRequest;
    private Category category;
    private Supplier supplier;
    private Product product;

    @BeforeEach
    void setUp() {
        entityMapper = new EntityMapper();
        productService = new ProductServiceImpl(productRepository, categoryRepository, supplierRepository, entityMapper);

        category = Category.builder().id(1L).name("Electronics").build();
        supplier = Supplier.builder().id(1L).name("Tech Supplier").build();

        productRequest = new ProductRequest();
        productRequest.setSku("SKU-100");
        productRequest.setName("Test Laptop");
        productRequest.setPrice(new BigDecimal("999.99"));
        productRequest.setCostPrice(new BigDecimal("700.00"));
        productRequest.setStockQuantity(20);
        productRequest.setMinStockLevel(5);
        productRequest.setReorderLevel(10);
        productRequest.setCategoryId(1L);
        productRequest.setSupplierId(1L);

        product = Product.builder()
                .id(1L)
                .sku("SKU-100")
                .name("Test Laptop")
                .price(new BigDecimal("999.99"))
                .costPrice(new BigDecimal("700.00"))
                .stockQuantity(20)
                .minStockLevel(5)
                .reorderLevel(10)
                .category(category)
                .supplier(supplier)
                .active(true)
                .build();
    }

    @Test
    @DisplayName("Create Product - Success")
    void testCreateProduct_Success() {
        when(productRepository.existsBySku("SKU-100")).thenReturn(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(supplierRepository.findById(1L)).thenReturn(Optional.of(supplier));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        ProductDto result = productService.createProduct(productRequest);

        assertNotNull(result);
        assertEquals("SKU-100", result.getSku());
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    @DisplayName("Create Product - Duplicate SKU Throws Exception")
    void testCreateProduct_DuplicateSku() {
        when(productRepository.existsBySku("SKU-100")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> productService.createProduct(productRequest));
        verify(productRepository, never()).save(any(Product.class));
    }
}
