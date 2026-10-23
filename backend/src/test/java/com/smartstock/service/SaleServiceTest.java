package com.smartstock.service;

import com.smartstock.dto.request.SaleItemRequest;
import com.smartstock.dto.request.SaleRequest;
import com.smartstock.dto.response.SaleDto;
import com.smartstock.entity.*;
import com.smartstock.exception.InsufficientStockException;
import com.smartstock.mapper.EntityMapper;
import com.smartstock.repository.ProductRepository;
import com.smartstock.repository.SaleRepository;
import com.smartstock.repository.StockMovementRepository;
import com.smartstock.repository.UserRepository;
import com.smartstock.service.impl.SaleServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings("null")
class SaleServiceTest {

    @Mock
    private SaleRepository saleRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private StockMovementRepository stockMovementRepository;

    private EntityMapper entityMapper;
    private SaleServiceImpl saleService;

    private User staffUser;
    private Product product;
    private SaleRequest saleRequest;

    @BeforeEach
    void setUp() {
        entityMapper = new EntityMapper();
        saleService = new SaleServiceImpl(saleRepository, productRepository, userRepository, stockMovementRepository, entityMapper);

        staffUser = User.builder().id(3L).username("staff").role(Role.ROLE_STAFF).build();
        product = Product.builder()
                .id(1L)
                .sku("PROD-001")
                .name("Wireless Headset")
                .price(new BigDecimal("150.00"))
                .stockQuantity(10) // Available stock = 10
                .active(true)
                .build();

        SaleItemRequest itemRequest = new SaleItemRequest();
        itemRequest.setProductId(1L);
        itemRequest.setQuantity(3);

        saleRequest = new SaleRequest();
        saleRequest.setCustomerName("Jane Doe");
        saleRequest.setItems(Collections.singletonList(itemRequest));
    }

    @Test
    @DisplayName("Create Sale - Sufficient Stock Success")
    void testCreateSale_SufficientStock_Success() {
        when(userRepository.findByUsername("staff")).thenReturn(Optional.of(staffUser));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(saleRepository.save(any(Sale.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SaleDto result = saleService.createSale(saleRequest, "staff");

        assertNotNull(result);
        assertEquals(7, product.getStockQuantity()); // Stock deducted 10 -> 7
        verify(productRepository, times(1)).save(product);
        verify(stockMovementRepository, times(1)).save(any(StockMovement.class));
        verify(saleRepository, times(1)).save(any(Sale.class));
    }

    @Test
    @DisplayName("Create Sale - Insufficient Stock Throws Exception & Rolls Back")
    void testCreateSale_InsufficientStock_Rollback() {
        // Requested qty = 15, but available = 10
        saleRequest.getItems().get(0).setQuantity(15);

        when(userRepository.findByUsername("staff")).thenReturn(Optional.of(staffUser));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        assertThrows(InsufficientStockException.class, () -> saleService.createSale(saleRequest, "staff"));

        assertEquals(10, product.getStockQuantity()); // Stock unchanged
        verify(saleRepository, never()).save(any(Sale.class));
        verify(stockMovementRepository, never()).save(any(StockMovement.class));
    }
}
