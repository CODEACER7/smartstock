package com.smartstock.service;

import com.smartstock.dto.response.PurchaseOrderDto;
import com.smartstock.entity.*;
import com.smartstock.exception.InvalidOperationException;
import com.smartstock.mapper.EntityMapper;
import com.smartstock.repository.ProductRepository;
import com.smartstock.repository.PurchaseOrderRepository;
import com.smartstock.repository.StockMovementRepository;
import com.smartstock.repository.UserRepository;
import com.smartstock.service.impl.PurchaseOrderServiceImpl;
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
class PurchaseOrderServiceTest {

    @Mock
    private PurchaseOrderRepository purchaseOrderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private StockMovementRepository stockMovementRepository;

    private EntityMapper entityMapper;
    private PurchaseOrderServiceImpl purchaseOrderService;

    private User manager;
    private Product product;
    private PurchaseOrder purchaseOrder;

    @BeforeEach
    void setUp() {
        entityMapper = new EntityMapper();
        purchaseOrderService = new PurchaseOrderServiceImpl(purchaseOrderRepository, null, productRepository, userRepository, stockMovementRepository, entityMapper);

        manager = User.builder().id(2L).username("manager").role(Role.ROLE_MANAGER).build();
        product = Product.builder().id(1L).name("Hard Drive").stockQuantity(10).build();

        purchaseOrder = PurchaseOrder.builder()
                .id(1L)
                .poNumber("PO-001")
                .status(POStatus.ORDERED)
                .build();

        PurchaseOrderItem item = PurchaseOrderItem.builder()
                .id(1L)
                .product(product)
                .quantity(20)
                .unitCost(new BigDecimal("50.00"))
                .subtotal(new BigDecimal("1000.00"))
                .build();

        purchaseOrder.addItem(item);
    }

    @Test
    @DisplayName("Receive PO - Stock Increases & Movement Recorded")
    void testReceivePO_Success() {
        when(purchaseOrderRepository.findById(1L)).thenReturn(Optional.of(purchaseOrder));
        when(userRepository.findByUsername("manager")).thenReturn(Optional.of(manager));
        when(purchaseOrderRepository.save(any(PurchaseOrder.class))).thenAnswer(i -> i.getArgument(0));

        PurchaseOrderDto result = purchaseOrderService.receivePurchaseOrder(1L, "manager");

        assertNotNull(result);
        assertEquals(POStatus.RECEIVED, purchaseOrder.getStatus());
        assertEquals(30, product.getStockQuantity()); // Stock 10 + 20 = 30
        verify(productRepository, times(1)).save(product);
        verify(stockMovementRepository, times(1)).save(any(StockMovement.class));
    }

    @Test
    @DisplayName("Receive PO - Cannot Receive Cancelled PO")
    void testReceivePO_CancelledOrderThrowsException() {
        purchaseOrder.setStatus(POStatus.CANCELLED);
        when(purchaseOrderRepository.findById(1L)).thenReturn(Optional.of(purchaseOrder));

        assertThrows(InvalidOperationException.class, () -> purchaseOrderService.receivePurchaseOrder(1L, "manager"));
        assertEquals(10, product.getStockQuantity()); // Unchanged
    }
}
