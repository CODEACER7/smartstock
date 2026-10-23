package com.smartstock.dto.response;

import com.smartstock.entity.POStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class PurchaseOrderDto {
    private Long id;
    private String poNumber;
    private SupplierDto supplier;
    private LocalDateTime orderDate;
    private LocalDate expectedDeliveryDate;
    private POStatus status;
    private BigDecimal totalAmount;
    private UserDto createdBy;
    private List<PurchaseOrderItemDto> items;

    public PurchaseOrderDto() {}

    public PurchaseOrderDto(Long id, String poNumber, SupplierDto supplier, LocalDateTime orderDate, LocalDate expectedDeliveryDate, POStatus status, BigDecimal totalAmount, UserDto createdBy, List<PurchaseOrderItemDto> items) {
        this.id = id;
        this.poNumber = poNumber;
        this.supplier = supplier;
        this.orderDate = orderDate;
        this.expectedDeliveryDate = expectedDeliveryDate;
        this.status = status;
        this.totalAmount = totalAmount;
        this.createdBy = createdBy;
        this.items = items;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPoNumber() { return poNumber; }
    public void setPoNumber(String poNumber) { this.poNumber = poNumber; }

    public SupplierDto getSupplier() { return supplier; }
    public void setSupplier(SupplierDto supplier) { this.supplier = supplier; }

    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }

    public LocalDate getExpectedDeliveryDate() { return expectedDeliveryDate; }
    public void setExpectedDeliveryDate(LocalDate expectedDeliveryDate) { this.expectedDeliveryDate = expectedDeliveryDate; }

    public POStatus getStatus() { return status; }
    public void setStatus(POStatus status) { this.status = status; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public UserDto getCreatedBy() { return createdBy; }
    public void setCreatedBy(UserDto createdBy) { this.createdBy = createdBy; }

    public List<PurchaseOrderItemDto> getItems() { return items; }
    public void setItems(List<PurchaseOrderItemDto> items) { this.items = items; }

    public static PurchaseOrderDtoBuilder builder() { return new PurchaseOrderDtoBuilder(); }

    public static class PurchaseOrderDtoBuilder {
        private Long id;
        private String poNumber;
        private SupplierDto supplier;
        private LocalDateTime orderDate;
        private LocalDate expectedDeliveryDate;
        private POStatus status;
        private BigDecimal totalAmount;
        private UserDto createdBy;
        private List<PurchaseOrderItemDto> items;

        public PurchaseOrderDtoBuilder id(Long id) { this.id = id; return this; }
        public PurchaseOrderDtoBuilder poNumber(String poNumber) { this.poNumber = poNumber; return this; }
        public PurchaseOrderDtoBuilder supplier(SupplierDto supplier) { this.supplier = supplier; return this; }
        public PurchaseOrderDtoBuilder orderDate(LocalDateTime orderDate) { this.orderDate = orderDate; return this; }
        public PurchaseOrderDtoBuilder expectedDeliveryDate(LocalDate expectedDeliveryDate) { this.expectedDeliveryDate = expectedDeliveryDate; return this; }
        public PurchaseOrderDtoBuilder status(POStatus status) { this.status = status; return this; }
        public PurchaseOrderDtoBuilder totalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; return this; }
        public PurchaseOrderDtoBuilder createdBy(UserDto createdBy) { this.createdBy = createdBy; return this; }
        public PurchaseOrderDtoBuilder items(List<PurchaseOrderItemDto> items) { this.items = items; return this; }

        public PurchaseOrderDto build() {
            return new PurchaseOrderDto(id, poNumber, supplier, orderDate, expectedDeliveryDate, status, totalAmount, createdBy, items);
        }
    }
}
