package com.smartstock.controller;

import com.smartstock.dto.request.StockAdjustmentRequest;
import com.smartstock.dto.response.ApiResponse;
import com.smartstock.dto.response.StockMovementDto;
import com.smartstock.entity.MovementType;
import com.smartstock.service.StockMovementService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/stock-movements")
public class StockMovementController {

    private final StockMovementService stockMovementService;

    public StockMovementController(StockMovementService stockMovementService) {
        this.stockMovementService = stockMovementService;
    }

    @PostMapping("/adjust")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<StockMovementDto>> adjustStock(
            @Valid @RequestBody StockAdjustmentRequest request,
            Authentication authentication) {
        StockMovementDto movement = stockMovementService.adjustStock(request, authentication.getName());
        return new ResponseEntity<>(ApiResponse.success("Stock adjustment recorded", movement), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<StockMovementDto>>> filterMovements(
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) MovementType type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<StockMovementDto> movements = stockMovementService.filterMovements(productId, type, startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(movements));
    }

    @GetMapping("/recent")
    public ResponseEntity<ApiResponse<List<StockMovementDto>>> getRecentMovements() {
        List<StockMovementDto> recent = stockMovementService.getRecentMovements();
        return ResponseEntity.ok(ApiResponse.success(recent));
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<ApiResponse<List<StockMovementDto>>> getMovementsByProduct(@PathVariable Long productId) {
        List<StockMovementDto> movements = stockMovementService.getMovementsByProduct(productId);
        return ResponseEntity.ok(ApiResponse.success(movements));
    }
}
