package com.smartstock.service;

import com.smartstock.dto.request.SupplierRequest;
import com.smartstock.dto.response.PurchaseOrderDto;
import com.smartstock.dto.response.SupplierDto;

import java.util.List;

public interface SupplierService {
    SupplierDto createSupplier(SupplierRequest request);
    SupplierDto updateSupplier(Long id, SupplierRequest request);
    SupplierDto getSupplierById(Long id);
    List<SupplierDto> getAllSuppliers();
    List<SupplierDto> searchSuppliers(String query);
    void deleteSupplier(Long id);
    List<PurchaseOrderDto> getSupplierPurchaseOrders(Long supplierId);
}
