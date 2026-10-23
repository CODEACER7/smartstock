package com.smartstock.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ProductDto {
    private Long id;
    private String sku;
    private String name;
    private String description;
    private BigDecimal price;
    private BigDecimal costPrice;
    private Integer stockQuantity;
    private Integer minStockLevel;
    private Integer reorderLevel;
    private CategoryDto category;
    private SupplierDto supplier;
    private Boolean active;
    private Boolean isLowStock;
    private Boolean isOutOfStock;
    private Integer recommendedReorderQty;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ProductDto() {}

    public ProductDto(Long id, String sku, String name, String description, BigDecimal price, BigDecimal costPrice, Integer stockQuantity, Integer minStockLevel, Integer reorderLevel, CategoryDto category, SupplierDto supplier, Boolean active, Boolean isLowStock, Boolean isOutOfStock, Integer recommendedReorderQty, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.sku = sku;
        this.name = name;
        this.description = description;
        this.price = price;
        this.costPrice = costPrice;
        this.stockQuantity = stockQuantity;
        this.minStockLevel = minStockLevel;
        this.reorderLevel = reorderLevel;
        this.category = category;
        this.supplier = supplier;
        this.active = active;
        this.isLowStock = isLowStock;
        this.isOutOfStock = isOutOfStock;
        this.recommendedReorderQty = recommendedReorderQty;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public BigDecimal getCostPrice() { return costPrice; }
    public void setCostPrice(BigDecimal costPrice) { this.costPrice = costPrice; }

    public Integer getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }

    public Integer getMinStockLevel() { return minStockLevel; }
    public void setMinStockLevel(Integer minStockLevel) { this.minStockLevel = minStockLevel; }

    public Integer getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(Integer reorderLevel) { this.reorderLevel = reorderLevel; }

    public CategoryDto getCategory() { return category; }
    public void setCategory(CategoryDto category) { this.category = category; }

    public SupplierDto getSupplier() { return supplier; }
    public void setSupplier(SupplierDto supplier) { this.supplier = supplier; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public Boolean getIsLowStock() { return isLowStock; }
    public void setIsLowStock(Boolean isLowStock) { this.isLowStock = isLowStock; }

    public Boolean getIsOutOfStock() { return isOutOfStock; }
    public void setIsOutOfStock(Boolean isOutOfStock) { this.isOutOfStock = isOutOfStock; }

    public Integer getRecommendedReorderQty() { return recommendedReorderQty; }
    public void setRecommendedReorderQty(Integer recommendedReorderQty) { this.recommendedReorderQty = recommendedReorderQty; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public static ProductDtoBuilder builder() { return new ProductDtoBuilder(); }

    public static class ProductDtoBuilder {
        private Long id;
        private String sku;
        private String name;
        private String description;
        private BigDecimal price;
        private BigDecimal costPrice;
        private Integer stockQuantity;
        private Integer minStockLevel;
        private Integer reorderLevel;
        private CategoryDto category;
        private SupplierDto supplier;
        private Boolean active;
        private Boolean isLowStock;
        private Boolean isOutOfStock;
        private Integer recommendedReorderQty;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public ProductDtoBuilder id(Long id) { this.id = id; return this; }
        public ProductDtoBuilder sku(String sku) { this.sku = sku; return this; }
        public ProductDtoBuilder name(String name) { this.name = name; return this; }
        public ProductDtoBuilder description(String description) { this.description = description; return this; }
        public ProductDtoBuilder price(BigDecimal price) { this.price = price; return this; }
        public ProductDtoBuilder costPrice(BigDecimal costPrice) { this.costPrice = costPrice; return this; }
        public ProductDtoBuilder stockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; return this; }
        public ProductDtoBuilder minStockLevel(Integer minStockLevel) { this.minStockLevel = minStockLevel; return this; }
        public ProductDtoBuilder reorderLevel(Integer reorderLevel) { this.reorderLevel = reorderLevel; return this; }
        public ProductDtoBuilder category(CategoryDto category) { this.category = category; return this; }
        public ProductDtoBuilder supplier(SupplierDto supplier) { this.supplier = supplier; return this; }
        public ProductDtoBuilder active(Boolean active) { this.active = active; return this; }
        public ProductDtoBuilder isLowStock(Boolean isLowStock) { this.isLowStock = isLowStock; return this; }
        public ProductDtoBuilder isOutOfStock(Boolean isOutOfStock) { this.isOutOfStock = isOutOfStock; return this; }
        public ProductDtoBuilder recommendedReorderQty(Integer recommendedReorderQty) { this.recommendedReorderQty = recommendedReorderQty; return this; }
        public ProductDtoBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public ProductDtoBuilder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public ProductDto build() {
            return new ProductDto(id, sku, name, description, price, costPrice, stockQuantity, minStockLevel, reorderLevel, category, supplier, active, isLowStock, isOutOfStock, recommendedReorderQty, createdAt, updatedAt);
        }
    }
}
