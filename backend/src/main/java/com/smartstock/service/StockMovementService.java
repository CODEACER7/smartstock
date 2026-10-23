package com.smartstock.service;

import com.smartstock.dto.request.StockAdjustmentRequest;
import com.smartstock.dto.response.StockMovementDto;
import com.smartstock.entity.MovementType;

import java.time.LocalDateTime;
import java.util.List;

public interface StockMovementService {
    StockMovementDto adjustStock(StockAdjustmentRequest request, String username);
    List<StockMovementDto> getAllMovements();
    List<StockMovementDto> getMovementsByProduct(Long productId);
    List<StockMovementDto> filterMovements(Long productId, MovementType type, LocalDateTime startDate, LocalDateTime endDate);
    List<StockMovementDto> getRecentMovements();
}
