package com.smartstock.service.impl;

import com.smartstock.dto.request.PurchaseOrderItemRequest;
import com.smartstock.dto.request.PurchaseOrderRequest;
import com.smartstock.dto.response.PurchaseOrderDto;
import com.smartstock.entity.*;
import com.smartstock.exception.InvalidOperationException;
import com.smartstock.exception.ResourceNotFoundException;
import com.smartstock.mapper.EntityMapper;
import com.smartstock.repository.*;
import com.smartstock.service.PurchaseOrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@SuppressWarnings("null")
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final StockMovementRepository stockMovementRepository;
    private final EntityMapper entityMapper;

    public PurchaseOrderServiceImpl(PurchaseOrderRepository purchaseOrderRepository, SupplierRepository supplierRepository, ProductRepository productRepository, UserRepository userRepository, StockMovementRepository stockMovementRepository, EntityMapper entityMapper) {
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.stockMovementRepository = stockMovementRepository;
        this.entityMapper = entityMapper;
    }

    @Override
    @Transactional
    public PurchaseOrderDto createPurchaseOrder(PurchaseOrderRequest request, String username) {
        Supplier supplier = supplierRepository.findById(request.getSupplierId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier", "id", request.getSupplierId()));

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        String poNumber = "PO-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-" +
                UUID.randomUUID().toString().substring(0, 4).toUpperCase();

        PurchaseOrder po = PurchaseOrder.builder()
                .poNumber(poNumber)
                .supplier(supplier)
                .orderDate(LocalDateTime.now())
                .expectedDeliveryDate(request.getExpectedDeliveryDate())
                .status(POStatus.ORDERED)
                .createdBy(user)
                .totalAmount(BigDecimal.ZERO)
                .build();

        BigDecimal grandTotal = BigDecimal.ZERO;

        for (PurchaseOrderItemRequest itemReq : request.getItems()) {
            if (itemReq.getQuantity() == null || itemReq.getQuantity() <= 0) {
                throw new InvalidOperationException("Item quantity must be greater than zero");
            }
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product", "id", itemReq.getProductId()));

            BigDecimal subtotal = itemReq.getUnitCost().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            grandTotal = grandTotal.add(subtotal);

            PurchaseOrderItem item = PurchaseOrderItem.builder()
                    .product(product)
                    .quantity(itemReq.getQuantity())
                    .unitCost(itemReq.getUnitCost())
                    .subtotal(subtotal)
                    .build();

            po.addItem(item);
        }

        po.setTotalAmount(grandTotal);
        PurchaseOrder savedPo = purchaseOrderRepository.save(po);
        return entityMapper.toPurchaseOrderDto(savedPo);
    }

    @Override
    public PurchaseOrderDto getPurchaseOrderById(Long id) {
        PurchaseOrder po = purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase Order", "id", id));
        return entityMapper.toPurchaseOrderDto(po);
    }

    @Override
    public PurchaseOrderDto getPurchaseOrderByPoNumber(String poNumber) {
        PurchaseOrder po = purchaseOrderRepository.findByPoNumber(poNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase Order", "PO Number", poNumber));
        return entityMapper.toPurchaseOrderDto(po);
    }

    @Override
    public List<PurchaseOrderDto> getAllPurchaseOrders() {
        return purchaseOrderRepository.findAll().stream()
                .map(entityMapper::toPurchaseOrderDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<PurchaseOrderDto> getPurchaseOrdersByStatus(POStatus status) {
        return purchaseOrderRepository.findByStatus(status).stream()
                .map(entityMapper::toPurchaseOrderDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public PurchaseOrderDto receivePurchaseOrder(Long id, String username) {
        PurchaseOrder po = purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase Order", "id", id));

        if (po.getStatus() == POStatus.CANCELLED) {
            throw new InvalidOperationException("Cannot receive a cancelled Purchase Order");
        }
        if (po.getStatus() == POStatus.RECEIVED) {
            throw new InvalidOperationException("Purchase Order has already been received");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        for (PurchaseOrderItem item : po.getItems()) {
            Product product = item.getProduct();
            int previousStock = product.getStockQuantity();
            int receivedQuantity = item.getQuantity();

            if (receivedQuantity <= 0) {
                throw new InvalidOperationException("Invalid received quantity for product: " + product.getName());
            }

            int newStock = previousStock + receivedQuantity;
            product.setStockQuantity(newStock);
            productRepository.save(product);

            StockMovement movement = StockMovement.builder()
                    .product(product)
                    .type(MovementType.PURCHASE)
                    .quantity(receivedQuantity)
                    .previousStock(previousStock)
                    .newStock(newStock)
                    .referenceNumber(po.getPoNumber())
                    .createdBy(user)
                    .timestamp(LocalDateTime.now())
                    .notes("Stock received from PO " + po.getPoNumber())
                    .build();

            stockMovementRepository.save(movement);
        }

        po.setStatus(POStatus.RECEIVED);
        PurchaseOrder updatedPo = purchaseOrderRepository.save(po);
        return entityMapper.toPurchaseOrderDto(updatedPo);
    }

    @Override
    @Transactional
    public PurchaseOrderDto cancelPurchaseOrder(Long id) {
        PurchaseOrder po = purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase Order", "id", id));

        if (po.getStatus() == POStatus.RECEIVED) {
            throw new InvalidOperationException("Cannot cancel an already received Purchase Order");
        }

        po.setStatus(POStatus.CANCELLED);
        PurchaseOrder updatedPo = purchaseOrderRepository.save(po);
        return entityMapper.toPurchaseOrderDto(updatedPo);
    }
}
