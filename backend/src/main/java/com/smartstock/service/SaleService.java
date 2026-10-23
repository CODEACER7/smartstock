package com.smartstock.service;

import com.smartstock.dto.request.SaleRequest;
import com.smartstock.dto.response.SaleDto;

import java.util.List;

public interface SaleService {
    SaleDto createSale(SaleRequest request, String username);
    SaleDto getSaleById(Long id);
    SaleDto getSaleByInvoiceNumber(String invoiceNumber);
    List<SaleDto> getAllSales();
    List<SaleDto> searchSales(String query);
    List<SaleDto> getSalesByUser(Long userId);
}
