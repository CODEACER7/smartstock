package com.smartstock.mapper;

import com.smartstock.dto.response.*;
import com.smartstock.entity.*;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.stream.Collectors;

@Component
public class EntityMapper {

    public UserDto toUserDto(User user) {
        if (user == null) return null;
        return UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .active(user.getActive())
                .createdAt(user.getCreatedAt())
                .build();
    }

    public CategoryDto toCategoryDto(Category category) {
        if (category == null) return null;
        return CategoryDto.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .createdAt(category.getCreatedAt())
                .build();
    }

    public CategoryDto toCategoryDto(Category category, long productCount) {
        if (category == null) return null;
        return CategoryDto.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .productCount(productCount)
                .createdAt(category.getCreatedAt())
                .build();
    }

    public SupplierDto toSupplierDto(Supplier supplier) {
        if (supplier == null) return null;
        return SupplierDto.builder()
                .id(supplier.getId())
                .name(supplier.getName())
                .contactPerson(supplier.getContactPerson())
                .email(supplier.getEmail())
                .phone(supplier.getPhone())
                .address(supplier.getAddress())
                .status(supplier.getStatus())
                .createdAt(supplier.getCreatedAt())
                .build();
    }

    public ProductDto toProductDto(Product product) {
        if (product == null) return null;
        return ProductDto.builder()
                .id(product.getId())
                .sku(product.getSku())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .costPrice(product.getCostPrice())
                .stockQuantity(product.getStockQuantity())
                .minStockLevel(product.getMinStockLevel())
                .reorderLevel(product.getReorderLevel())
                .category(toCategoryDto(product.getCategory()))
                .supplier(toSupplierDto(product.getSupplier()))
                .active(product.getActive())
                .isLowStock(product.isLowStock())
                .isOutOfStock(product.isOutOfStock())
                .recommendedReorderQty(product.reorderQty())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }

    public PurchaseOrderItemDto toPurchaseOrderItemDto(PurchaseOrderItem item) {
        if (item == null) return null;
        return PurchaseOrderItemDto.builder()
                .id(item.getId())
                .product(toProductDto(item.getProduct()))
                .quantity(item.getQuantity())
                .unitCost(item.getUnitCost())
                .subtotal(item.getSubtotal())
                .build();
    }

    public PurchaseOrderDto toPurchaseOrderDto(PurchaseOrder po) {
        if (po == null) return null;
        return PurchaseOrderDto.builder()
                .id(po.getId())
                .poNumber(po.getPoNumber())
                .supplier(toSupplierDto(po.getSupplier()))
                .orderDate(po.getOrderDate())
                .expectedDeliveryDate(po.getExpectedDeliveryDate())
                .status(po.getStatus())
                .totalAmount(po.getTotalAmount())
                .createdBy(toUserDto(po.getCreatedBy()))
                .items(po.getItems() != null ?
                        po.getItems().stream().map(this::toPurchaseOrderItemDto).collect(Collectors.toList()) :
                        Collections.emptyList())
                .build();
    }

    public SaleItemDto toSaleItemDto(SaleItem item) {
        if (item == null) return null;
        return SaleItemDto.builder()
                .id(item.getId())
                .product(toProductDto(item.getProduct()))
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .subtotal(item.getSubtotal())
                .build();
    }

    public SaleDto toSaleDto(Sale sale) {
        if (sale == null) return null;
        return SaleDto.builder()
                .id(sale.getId())
                .invoiceNumber(sale.getInvoiceNumber())
                .saleDate(sale.getSaleDate())
                .customerName(sale.getCustomerName())
                .customerContact(sale.getCustomerContact())
                .user(toUserDto(sale.getUser()))
                .totalAmount(sale.getTotalAmount())
                .items(sale.getItems() != null ?
                        sale.getItems().stream().map(this::toSaleItemDto).collect(Collectors.toList()) :
                        Collections.emptyList())
                .build();
    }

    public StockMovementDto toStockMovementDto(StockMovement sm) {
        if (sm == null) return null;
        return StockMovementDto.builder()
                .id(sm.getId())
                .product(toProductDto(sm.getProduct()))
                .type(sm.getType())
                .quantity(sm.getQuantity())
                .previousStock(sm.getPreviousStock())
                .newStock(sm.getNewStock())
                .referenceNumber(sm.getReferenceNumber())
                .createdBy(toUserDto(sm.getCreatedBy()))
                .timestamp(sm.getTimestamp())
                .notes(sm.getNotes())
                .build();
    }
}
