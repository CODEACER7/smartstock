package com.smartstock.dto.response;

import java.math.BigDecimal;

public class SaleItemDto {
    private Long id;
    private ProductDto product;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;

    public SaleItemDto() {}

    public SaleItemDto(Long id, ProductDto product, Integer quantity, BigDecimal unitPrice, BigDecimal subtotal) {
        this.id = id;
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = subtotal;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ProductDto getProduct() { return product; }
    public void setProduct(ProductDto product) { this.product = product; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }

    public static SaleItemDtoBuilder builder() { return new SaleItemDtoBuilder(); }

    public static class SaleItemDtoBuilder {
        private Long id;
        private ProductDto product;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal subtotal;

        public SaleItemDtoBuilder id(Long id) { this.id = id; return this; }
        public SaleItemDtoBuilder product(ProductDto product) { this.product = product; return this; }
        public SaleItemDtoBuilder quantity(Integer quantity) { this.quantity = quantity; return this; }
        public SaleItemDtoBuilder unitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; return this; }
        public SaleItemDtoBuilder subtotal(BigDecimal subtotal) { this.subtotal = subtotal; return this; }

        public SaleItemDto build() {
            return new SaleItemDto(id, product, quantity, unitPrice, subtotal);
        }
    }
}
