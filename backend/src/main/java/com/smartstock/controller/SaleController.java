package com.smartstock.controller;

import com.smartstock.dto.request.SaleRequest;
import com.smartstock.dto.response.ApiResponse;
import com.smartstock.dto.response.SaleDto;
import com.smartstock.service.SaleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sales")
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
public class SaleController {

    private final SaleService saleService;

    public SaleController(SaleService saleService) {
        this.saleService = saleService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<SaleDto>> createSale(
            @Valid @RequestBody SaleRequest request,
            Authentication authentication) {
        SaleDto sale = saleService.createSale(request, authentication.getName());
        return new ResponseEntity<>(ApiResponse.success("Sale completed successfully", sale), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SaleDto>> getSaleById(@PathVariable Long id) {
        SaleDto sale = saleService.getSaleById(id);
        return ResponseEntity.ok(ApiResponse.success(sale));
    }

    @GetMapping("/invoice/{invoiceNumber}")
    public ResponseEntity<ApiResponse<SaleDto>> getSaleByInvoiceNumber(@PathVariable String invoiceNumber) {
        SaleDto sale = saleService.getSaleByInvoiceNumber(invoiceNumber);
        return ResponseEntity.ok(ApiResponse.success(sale));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<SaleDto>>> getAllSales(@RequestParam(required = false) String search) {
        List<SaleDto> sales = saleService.searchSales(search);
        return ResponseEntity.ok(ApiResponse.success(sales));
    }
}
