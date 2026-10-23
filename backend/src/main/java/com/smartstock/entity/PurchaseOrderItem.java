package com.smartstock.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "purchase_order_items")
public class PurchaseOrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_order_id", nullable = false)
    private PurchaseOrder purchaseOrder;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "unit_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitCost;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;

    public PurchaseOrderItem() {}

    public PurchaseOrderItem(Long id, PurchaseOrder purchaseOrder, Product product, Integer quantity, BigDecimal unitCost, BigDecimal subtotal) {
        this.id = id;
        this.purchaseOrder = purchaseOrder;
        this.product = product;
        this.quantity = quantity;
        this.unitCost = unitCost;
        this.subtotal = subtotal;
        calculateSubtotal();
    }

    @PrePersist
    @PreUpdate
    protected void calculateSubtotal() {
        if (unitCost != null && quantity != null) {
            subtotal = unitCost.multiply(BigDecimal.valueOf(quantity));
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public PurchaseOrder getPurchaseOrder() { return purchaseOrder; }
    public void setPurchaseOrder(PurchaseOrder purchaseOrder) { this.purchaseOrder = purchaseOrder; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public BigDecimal getUnitCost() { return unitCost; }
    public void setUnitCost(BigDecimal unitCost) { this.unitCost = unitCost; }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }

    public static PurchaseOrderItemBuilder builder() { return new PurchaseOrderItemBuilder(); }

    public static class PurchaseOrderItemBuilder {
        private Long id;
        private PurchaseOrder purchaseOrder;
        private Product product;
        private Integer quantity;
        private BigDecimal unitCost;
        private BigDecimal subtotal;

        public PurchaseOrderItemBuilder id(Long id) { this.id = id; return this; }
        public PurchaseOrderItemBuilder purchaseOrder(PurchaseOrder purchaseOrder) { this.purchaseOrder = purchaseOrder; return this; }
        public PurchaseOrderItemBuilder product(Product product) { this.product = product; return this; }
        public PurchaseOrderItemBuilder quantity(Integer quantity) { this.quantity = quantity; return this; }
        public PurchaseOrderItemBuilder unitCost(BigDecimal unitCost) { this.unitCost = unitCost; return this; }
        public PurchaseOrderItemBuilder subtotal(BigDecimal subtotal) { this.subtotal = subtotal; return this; }

        public PurchaseOrderItem build() {
            return new PurchaseOrderItem(id, purchaseOrder, product, quantity, unitCost, subtotal);
        }
    }
}
