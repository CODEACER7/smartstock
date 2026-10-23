package com.smartstock.dto.response;

import java.math.BigDecimal;

public class ReorderSuggestionDto {
    private ProductDto product;
    private Integer currentStock;
    private Integer reorderLevel;
    private Integer suggestedReorderQty;
    private BigDecimal estimatedCost;

    public ReorderSuggestionDto() {}

    public ReorderSuggestionDto(ProductDto product, Integer currentStock, Integer reorderLevel, Integer suggestedReorderQty, BigDecimal estimatedCost) {
        this.product = product;
        this.currentStock = currentStock;
        this.reorderLevel = reorderLevel;
        this.suggestedReorderQty = suggestedReorderQty;
        this.estimatedCost = estimatedCost;
    }

    public ProductDto getProduct() { return product; }
    public void setProduct(ProductDto product) { this.product = product; }

    public Integer getCurrentStock() { return currentStock; }
    public void setCurrentStock(Integer currentStock) { this.currentStock = currentStock; }

    public Integer getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(Integer reorderLevel) { this.reorderLevel = reorderLevel; }

    public Integer getSuggestedReorderQty() { return suggestedReorderQty; }
    public void setSuggestedReorderQty(Integer suggestedReorderQty) { this.suggestedReorderQty = suggestedReorderQty; }

    public BigDecimal getEstimatedCost() { return estimatedCost; }
    public void setEstimatedCost(BigDecimal estimatedCost) { this.estimatedCost = estimatedCost; }

    public static ReorderSuggestionDtoBuilder builder() { return new ReorderSuggestionDtoBuilder(); }

    public static class ReorderSuggestionDtoBuilder {
        private ProductDto product;
        private Integer currentStock;
        private Integer reorderLevel;
        private Integer suggestedReorderQty;
        private BigDecimal estimatedCost;

        public ReorderSuggestionDtoBuilder product(ProductDto product) { this.product = product; return this; }
        public ReorderSuggestionDtoBuilder currentStock(Integer currentStock) { this.currentStock = currentStock; return this; }
        public ReorderSuggestionDtoBuilder reorderLevel(Integer reorderLevel) { this.reorderLevel = reorderLevel; return this; }
        public ReorderSuggestionDtoBuilder suggestedReorderQty(Integer suggestedReorderQty) { this.suggestedReorderQty = suggestedReorderQty; return this; }
        public ReorderSuggestionDtoBuilder estimatedCost(BigDecimal estimatedCost) { this.estimatedCost = estimatedCost; return this; }

        public ReorderSuggestionDto build() {
            return new ReorderSuggestionDto(product, currentStock, reorderLevel, suggestedReorderQty, estimatedCost);
        }
    }
}
