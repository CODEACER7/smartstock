package com.smartstock.dto.response;

import java.math.BigDecimal;

public class PurchaseOrderItemDto {
    private Long id;
    private ProductDto product;
    private Integer quantity;
    private BigDecimal unitCost;
    private BigDecimal subtotal;

    public PurchaseOrderItemDto() {}

    public PurchaseOrderItemDto(Long id, ProductDto product, Integer quantity, BigDecimal unitCost, BigDecimal subtotal) {
        this.id = id;
        this.product = product;
        this.quantity = quantity;
        this.unitCost = unitCost;
        this.subtotal = subtotal;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ProductDto getProduct() { return product; }
    public void setProduct(ProductDto product) { this.product = product; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public BigDecimal getUnitCost() { return unitCost; }
    public void setUnitCost(BigDecimal unitCost) { this.unitCost = unitCost; }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }

    public static PurchaseOrderItemDtoBuilder builder() { return new PurchaseOrderItemDtoBuilder(); }

    public static class PurchaseOrderItemDtoBuilder {
        private Long id;
        private ProductDto product;
        private Integer quantity;
        private BigDecimal unitCost;
        private BigDecimal subtotal;

        public PurchaseOrderItemDtoBuilder id(Long id) { this.id = id; return this; }
        public PurchaseOrderItemDtoBuilder product(ProductDto product) { this.product = product; return this; }
        public PurchaseOrderItemDtoBuilder quantity(Integer quantity) { this.quantity = quantity; return this; }
        public PurchaseOrderItemDtoBuilder unitCost(BigDecimal unitCost) { this.unitCost = unitCost; return this; }
        public PurchaseOrderItemDtoBuilder subtotal(BigDecimal subtotal) { this.subtotal = subtotal; return this; }

        public PurchaseOrderItemDto build() {
            return new PurchaseOrderItemDto(id, product, quantity, unitCost, subtotal);
        }
    }
}
