package com.smartstock.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

public class PurchaseOrderRequest {

    @NotNull(message = "Supplier ID is required")
    private Long supplierId;

    private LocalDate expectedDeliveryDate;

    @NotEmpty(message = "Purchase order must contain at least one item")
    private List<PurchaseOrderItemRequest> items;

    public PurchaseOrderRequest() {}

    public PurchaseOrderRequest(Long supplierId, LocalDate expectedDeliveryDate, List<PurchaseOrderItemRequest> items) {
        this.supplierId = supplierId;
        this.expectedDeliveryDate = expectedDeliveryDate;
        this.items = items;
    }

    public Long getSupplierId() { return supplierId; }
    public void setSupplierId(Long supplierId) { this.supplierId = supplierId; }

    public LocalDate getExpectedDeliveryDate() { return expectedDeliveryDate; }
    public void setExpectedDeliveryDate(LocalDate expectedDeliveryDate) { this.expectedDeliveryDate = expectedDeliveryDate; }

    public List<PurchaseOrderItemRequest> getItems() { return items; }
    public void setItems(List<PurchaseOrderItemRequest> items) { this.items = items; }
}
