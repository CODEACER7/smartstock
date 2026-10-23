package com.smartstock.dto.request;

import com.smartstock.entity.MovementType;
import jakarta.validation.constraints.NotNull;

public class StockAdjustmentRequest {

    @NotNull(message = "Product ID is required")
    private Long productId;

    @NotNull(message = "Movement type is required")
    private MovementType type;

    @NotNull(message = "Quantity change is required")
    private Integer quantity;

    private String notes;

    public StockAdjustmentRequest() {}

    public StockAdjustmentRequest(Long productId, MovementType type, Integer quantity, String notes) {
        this.productId = productId;
        this.type = type;
        this.quantity = quantity;
        this.notes = notes;
    }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public MovementType getType() { return type; }
    public void setType(MovementType type) { this.type = type; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
