package com.smartstock.controller;

import com.smartstock.dto.request.PurchaseOrderRequest;
import com.smartstock.dto.response.ApiResponse;
import com.smartstock.dto.response.PurchaseOrderDto;
import com.smartstock.entity.POStatus;
import com.smartstock.service.PurchaseOrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/purchase-orders")
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;

    public PurchaseOrderController(PurchaseOrderService purchaseOrderService) {
        this.purchaseOrderService = purchaseOrderService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PurchaseOrderDto>> createPurchaseOrder(
            @Valid @RequestBody PurchaseOrderRequest request,
            Authentication authentication) {
        PurchaseOrderDto created = purchaseOrderService.createPurchaseOrder(request, authentication.getName());
        return new ResponseEntity<>(ApiResponse.success("Purchase order created successfully", created), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PurchaseOrderDto>> getPurchaseOrderById(@PathVariable Long id) {
        PurchaseOrderDto po = purchaseOrderService.getPurchaseOrderById(id);
        return ResponseEntity.ok(ApiResponse.success(po));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PurchaseOrderDto>>> getAllPurchaseOrders(
            @RequestParam(required = false) POStatus status) {
        List<PurchaseOrderDto> pos = status != null ?
                purchaseOrderService.getPurchaseOrdersByStatus(status) :
                purchaseOrderService.getAllPurchaseOrders();
        return ResponseEntity.ok(ApiResponse.success(pos));
    }

    @PutMapping("/{id}/receive")
    public ResponseEntity<ApiResponse<PurchaseOrderDto>> receivePurchaseOrder(
            @PathVariable Long id,
            Authentication authentication) {
        PurchaseOrderDto received = purchaseOrderService.receivePurchaseOrder(id, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Purchase order stock received successfully", received));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<PurchaseOrderDto>> cancelPurchaseOrder(@PathVariable Long id) {
        PurchaseOrderDto cancelled = purchaseOrderService.cancelPurchaseOrder(id);
        return ResponseEntity.ok(ApiResponse.success("Purchase order cancelled successfully", cancelled));
    }
}
