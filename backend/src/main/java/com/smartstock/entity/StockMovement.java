package com.smartstock.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_movements", indexes = {
        @Index(name = "idx_stock_movements_product_id", columnList = "product_id"),
        @Index(name = "idx_stock_movements_created_at", columnList = "created_at")
})
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MovementType type;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "previous_stock", nullable = false)
    private Integer previousStock;

    @Column(name = "new_stock", nullable = false)
    private Integer newStock;

    @Column(name = "reference_number", length = 100)
    private String referenceNumber;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "created_by_user_id")
    private User createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime timestamp;

    @Column(length = 500)
    private String notes;

    public StockMovement() {}

    public StockMovement(Long id, Product product, MovementType type, Integer quantity, Integer previousStock, Integer newStock, String referenceNumber, User createdBy, LocalDateTime timestamp, String notes) {
        this.id = id;
        this.product = product;
        this.type = type;
        this.quantity = quantity;
        this.previousStock = previousStock;
        this.newStock = newStock;
        this.referenceNumber = referenceNumber;
        this.createdBy = createdBy;
        this.timestamp = timestamp;
        this.notes = notes;
    }

    @PrePersist
    protected void onCreate() {
        if (timestamp == null) {
            timestamp = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public MovementType getType() { return type; }
    public void setType(MovementType type) { this.type = type; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public Integer getPreviousStock() { return previousStock; }
    public void setPreviousStock(Integer previousStock) { this.previousStock = previousStock; }

    public Integer getNewStock() { return newStock; }
    public void setNewStock(Integer newStock) { this.newStock = newStock; }

    public String getReferenceNumber() { return referenceNumber; }
    public void setReferenceNumber(String referenceNumber) { this.referenceNumber = referenceNumber; }

    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public static StockMovementBuilder builder() { return new StockMovementBuilder(); }

    public static class StockMovementBuilder {
        private Long id;
        private Product product;
        private MovementType type;
        private Integer quantity;
        private Integer previousStock;
        private Integer newStock;
        private String referenceNumber;
        private User createdBy;
        private LocalDateTime timestamp;
        private String notes;

        public StockMovementBuilder id(Long id) { this.id = id; return this; }
        public StockMovementBuilder product(Product product) { this.product = product; return this; }
        public StockMovementBuilder type(MovementType type) { this.type = type; return this; }
        public StockMovementBuilder quantity(Integer quantity) { this.quantity = quantity; return this; }
        public StockMovementBuilder previousStock(Integer previousStock) { this.previousStock = previousStock; return this; }
        public StockMovementBuilder newStock(Integer newStock) { this.newStock = newStock; return this; }
        public StockMovementBuilder referenceNumber(String referenceNumber) { this.referenceNumber = referenceNumber; return this; }
        public StockMovementBuilder createdBy(User createdBy) { this.createdBy = createdBy; return this; }
        public StockMovementBuilder timestamp(LocalDateTime timestamp) { this.timestamp = timestamp; return this; }
        public StockMovementBuilder notes(String notes) { this.notes = notes; return this; }

        public StockMovement build() {
            return new StockMovement(id, product, type, quantity, previousStock, newStock, referenceNumber, createdBy, timestamp, notes);
        }
    }
}
