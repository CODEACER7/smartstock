package com.smartstock.service.impl;

import com.smartstock.dto.request.StockAdjustmentRequest;
import com.smartstock.dto.response.StockMovementDto;
import com.smartstock.entity.*;
import com.smartstock.exception.InvalidOperationException;
import com.smartstock.exception.ResourceNotFoundException;
import com.smartstock.mapper.EntityMapper;
import com.smartstock.repository.ProductRepository;
import com.smartstock.repository.StockMovementRepository;
import com.smartstock.repository.UserRepository;
import com.smartstock.service.StockMovementService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@SuppressWarnings("null")
public class StockMovementServiceImpl implements StockMovementService {

    private final StockMovementRepository stockMovementRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final EntityMapper entityMapper;

    public StockMovementServiceImpl(StockMovementRepository stockMovementRepository, ProductRepository productRepository, UserRepository userRepository, EntityMapper entityMapper) {
        this.stockMovementRepository = stockMovementRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.entityMapper = entityMapper;
    }

    @Override
    @Transactional
    public StockMovementDto adjustStock(StockAdjustmentRequest request, String username) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", request.getProductId()));

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        int previousStock = product.getStockQuantity();
        int adjustmentQty = request.getQuantity();

        int newStock = previousStock + adjustmentQty;
        if (newStock < 0) {
            throw new InvalidOperationException("Stock adjustment cannot result in negative stock quantity");
        }

        product.setStockQuantity(newStock);
        productRepository.save(product);

        String refNum = "ADJ-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        StockMovement movement = StockMovement.builder()
                .product(product)
                .type(request.getType() != null ? request.getType() : MovementType.ADJUSTMENT)
                .quantity(Math.abs(adjustmentQty))
                .previousStock(previousStock)
                .newStock(newStock)
                .referenceNumber(refNum)
                .createdBy(user)
                .timestamp(LocalDateTime.now())
                .notes(request.getNotes() != null ? request.getNotes() : "Manual stock adjustment")
                .build();

        StockMovement savedMovement = stockMovementRepository.save(movement);
        return entityMapper.toStockMovementDto(savedMovement);
    }

    @Override
    public List<StockMovementDto> getAllMovements() {
        return stockMovementRepository.findAll().stream()
                .map(entityMapper::toStockMovementDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<StockMovementDto> getMovementsByProduct(Long productId) {
        return stockMovementRepository.findByProductIdOrderByTimestampDesc(productId).stream()
                .map(entityMapper::toStockMovementDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<StockMovementDto> filterMovements(Long productId, MovementType type, LocalDateTime startDate, LocalDateTime endDate) {
        return stockMovementRepository.filterMovements(productId, type, startDate, endDate).stream()
                .map(entityMapper::toStockMovementDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<StockMovementDto> getRecentMovements() {
        return stockMovementRepository.findTop20ByOrderByTimestampDesc().stream()
                .map(entityMapper::toStockMovementDto)
                .collect(Collectors.toList());
    }
}
