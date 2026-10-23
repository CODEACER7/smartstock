package com.smartstock.dto.response;

import java.time.LocalDateTime;

public class CategoryDto {
    private Long id;
    private String name;
    private String description;
    private Long productCount;
    private LocalDateTime createdAt;

    public CategoryDto() {}

    public CategoryDto(Long id, String name, String description, Long productCount, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.productCount = productCount;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Long getProductCount() { return productCount; }
    public void setProductCount(Long productCount) { this.productCount = productCount; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static CategoryDtoBuilder builder() { return new CategoryDtoBuilder(); }

    public static class CategoryDtoBuilder {
        private Long id;
        private String name;
        private String description;
        private Long productCount;
        private LocalDateTime createdAt;

        public CategoryDtoBuilder id(Long id) { this.id = id; return this; }
        public CategoryDtoBuilder name(String name) { this.name = name; return this; }
        public CategoryDtoBuilder description(String description) { this.description = description; return this; }
        public CategoryDtoBuilder productCount(Long productCount) { this.productCount = productCount; return this; }
        public CategoryDtoBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public CategoryDto build() {
            return new CategoryDto(id, name, description, productCount, createdAt);
        }
    }
}
