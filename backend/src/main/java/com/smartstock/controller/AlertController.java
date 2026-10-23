package com.smartstock.controller;

import com.smartstock.dto.response.ApiResponse;
import com.smartstock.dto.response.ProductDto;
import com.smartstock.dto.response.ReorderSuggestionDto;
import com.smartstock.service.AlertService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping("/low-stock")
    public ResponseEntity<ApiResponse<List<ProductDto>>> getLowStockAlerts() {
        List<ProductDto> alerts = alertService.getLowStockAlerts();
        return ResponseEntity.ok(ApiResponse.success(alerts));
    }

    @GetMapping("/out-of-stock")
    public ResponseEntity<ApiResponse<List<ProductDto>>> getOutOfStockAlerts() {
        List<ProductDto> alerts = alertService.getOutOfStockAlerts();
        return ResponseEntity.ok(ApiResponse.success(alerts));
    }

    @GetMapping("/reorder-suggestions")
    public ResponseEntity<ApiResponse<List<ReorderSuggestionDto>>> getReorderSuggestions() {
        List<ReorderSuggestionDto> suggestions = alertService.getReorderSuggestions();
        return ResponseEntity.ok(ApiResponse.success(suggestions));
    }
}
