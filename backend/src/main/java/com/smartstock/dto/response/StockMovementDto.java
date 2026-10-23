package com.smartstock.dto.response;

import com.smartstock.entity.MovementType;
import java.time.LocalDateTime;

public class StockMovementDto {
    private Long id;
    private ProductDto product;
    private MovementType type;
    private Integer quantity;
    private Integer previousStock;
    private Integer newStock;
    private String referenceNumber;
    private UserDto createdBy;
    private LocalDateTime timestamp;
    private String notes;

    public StockMovementDto() {}

    public StockMovementDto(Long id, ProductDto product, MovementType type, Integer quantity, Integer previousStock, Integer newStock, String referenceNumber, UserDto createdBy, LocalDateTime timestamp, String notes) {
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

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ProductDto getProduct() { return product; }
    public void setProduct(ProductDto product) { this.product = product; }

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

    public UserDto getCreatedBy() { return createdBy; }
    public void setCreatedBy(UserDto createdBy) { this.createdBy = createdBy; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public static StockMovementDtoBuilder builder() { return new StockMovementDtoBuilder(); }

    public static class StockMovementDtoBuilder {
        private Long id;
        private ProductDto product;
        private MovementType type;
        private Integer quantity;
        private Integer previousStock;
        private Integer newStock;
        private String referenceNumber;
        private UserDto createdBy;
        private LocalDateTime timestamp;
        private String notes;

        public StockMovementDtoBuilder id(Long id) { this.id = id; return this; }
        public StockMovementDtoBuilder product(ProductDto product) { this.product = product; return this; }
        public StockMovementDtoBuilder type(MovementType type) { this.type = type; return this; }
        public StockMovementDtoBuilder quantity(Integer quantity) { this.quantity = quantity; return this; }
        public StockMovementDtoBuilder previousStock(Integer previousStock) { this.previousStock = previousStock; return this; }
        public StockMovementDtoBuilder newStock(Integer newStock) { this.newStock = newStock; return this; }
        public StockMovementDtoBuilder referenceNumber(String referenceNumber) { this.referenceNumber = referenceNumber; return this; }
        public StockMovementDtoBuilder createdBy(UserDto createdBy) { this.createdBy = createdBy; return this; }
        public StockMovementDtoBuilder timestamp(LocalDateTime timestamp) { this.timestamp = timestamp; return this; }
        public StockMovementDtoBuilder notes(String notes) { this.notes = notes; return this; }

        public StockMovementDto build() {
            return new StockMovementDto(id, product, type, quantity, previousStock, newStock, referenceNumber, createdBy, timestamp, notes);
        }
    }
}
