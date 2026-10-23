package com.smartstock.service;

import com.smartstock.dto.request.PurchaseOrderRequest;
import com.smartstock.dto.response.PurchaseOrderDto;
import com.smartstock.entity.POStatus;

import java.util.List;

public interface PurchaseOrderService {
    PurchaseOrderDto createPurchaseOrder(PurchaseOrderRequest request, String username);
    PurchaseOrderDto getPurchaseOrderById(Long id);
    PurchaseOrderDto getPurchaseOrderByPoNumber(String poNumber);
    List<PurchaseOrderDto> getAllPurchaseOrders();
    List<PurchaseOrderDto> getPurchaseOrdersByStatus(POStatus status);
    PurchaseOrderDto receivePurchaseOrder(Long id, String username);
    PurchaseOrderDto cancelPurchaseOrder(Long id);
}
