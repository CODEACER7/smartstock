package com.smartstock.dto.response;

import java.math.BigDecimal;

public class DashboardSummaryDto {
    private long totalProducts;
    private long totalCategories;
    private long totalSuppliers;
    private BigDecimal totalStockValue;
    private long lowStockProductsCount;
    private long outOfStockProductsCount;
    private BigDecimal todaySalesRevenue;
    private long todaySalesCount;
    private BigDecimal totalLifetimeSales;
    private long totalPurchaseOrdersCount;
    private long pendingPurchaseOrdersCount;

    public DashboardSummaryDto() {}

    public DashboardSummaryDto(long totalProducts, long totalCategories, long totalSuppliers, BigDecimal totalStockValue, long lowStockProductsCount, long outOfStockProductsCount, BigDecimal todaySalesRevenue, long todaySalesCount, BigDecimal totalLifetimeSales, long totalPurchaseOrdersCount, long pendingPurchaseOrdersCount) {
        this.totalProducts = totalProducts;
        this.totalCategories = totalCategories;
        this.totalSuppliers = totalSuppliers;
        this.totalStockValue = totalStockValue;
        this.lowStockProductsCount = lowStockProductsCount;
        this.outOfStockProductsCount = outOfStockProductsCount;
        this.todaySalesRevenue = todaySalesRevenue;
        this.todaySalesCount = todaySalesCount;
        this.totalLifetimeSales = totalLifetimeSales;
        this.totalPurchaseOrdersCount = totalPurchaseOrdersCount;
        this.pendingPurchaseOrdersCount = pendingPurchaseOrdersCount;
    }

    public long getTotalProducts() { return totalProducts; }
    public void setTotalProducts(long totalProducts) { this.totalProducts = totalProducts; }

    public long getTotalCategories() { return totalCategories; }
    public void setTotalCategories(long totalCategories) { this.totalCategories = totalCategories; }

    public long getTotalSuppliers() { return totalSuppliers; }
    public void setTotalSuppliers(long totalSuppliers) { this.totalSuppliers = totalSuppliers; }

    public BigDecimal getTotalStockValue() { return totalStockValue; }
    public void setTotalStockValue(BigDecimal totalStockValue) { this.totalStockValue = totalStockValue; }

    public long getLowStockProductsCount() { return lowStockProductsCount; }
    public void setLowStockProductsCount(long lowStockProductsCount) { this.lowStockProductsCount = lowStockProductsCount; }

    public long getOutOfStockProductsCount() { return outOfStockProductsCount; }
    public void setOutOfStockProductsCount(long outOfStockProductsCount) { this.outOfStockProductsCount = outOfStockProductsCount; }

    public BigDecimal getTodaySalesRevenue() { return todaySalesRevenue; }
    public void setTodaySalesRevenue(BigDecimal todaySalesRevenue) { this.todaySalesRevenue = todaySalesRevenue; }

    public long getTodaySalesCount() { return todaySalesCount; }
    public void setTodaySalesCount(long todaySalesCount) { this.todaySalesCount = todaySalesCount; }

    public BigDecimal getTotalLifetimeSales() { return totalLifetimeSales; }
    public void setTotalLifetimeSales(BigDecimal totalLifetimeSales) { this.totalLifetimeSales = totalLifetimeSales; }

    public long getTotalPurchaseOrdersCount() { return totalPurchaseOrdersCount; }
    public void setTotalPurchaseOrdersCount(long totalPurchaseOrdersCount) { this.totalPurchaseOrdersCount = totalPurchaseOrdersCount; }

    public long getPendingPurchaseOrdersCount() { return pendingPurchaseOrdersCount; }
    public void setPendingPurchaseOrdersCount(long pendingPurchaseOrdersCount) { this.pendingPurchaseOrdersCount = pendingPurchaseOrdersCount; }

    public static DashboardSummaryDtoBuilder builder() { return new DashboardSummaryDtoBuilder(); }

    public static class DashboardSummaryDtoBuilder {
        private long totalProducts;
        private long totalCategories;
        private long totalSuppliers;
        private BigDecimal totalStockValue;
        private long lowStockProductsCount;
        private long outOfStockProductsCount;
        private BigDecimal todaySalesRevenue;
        private long todaySalesCount;
        private BigDecimal totalLifetimeSales;
        private long totalPurchaseOrdersCount;
        private long pendingPurchaseOrdersCount;

        public DashboardSummaryDtoBuilder totalProducts(long totalProducts) { this.totalProducts = totalProducts; return this; }
        public DashboardSummaryDtoBuilder totalCategories(long totalCategories) { this.totalCategories = totalCategories; return this; }
        public DashboardSummaryDtoBuilder totalSuppliers(long totalSuppliers) { this.totalSuppliers = totalSuppliers; return this; }
        public DashboardSummaryDtoBuilder totalStockValue(BigDecimal totalStockValue) { this.totalStockValue = totalStockValue; return this; }
        public DashboardSummaryDtoBuilder lowStockProductsCount(long lowStockProductsCount) { this.lowStockProductsCount = lowStockProductsCount; return this; }
        public DashboardSummaryDtoBuilder outOfStockProductsCount(long outOfStockProductsCount) { this.outOfStockProductsCount = outOfStockProductsCount; return this; }
        public DashboardSummaryDtoBuilder todaySalesRevenue(BigDecimal todaySalesRevenue) { this.todaySalesRevenue = todaySalesRevenue; return this; }
        public DashboardSummaryDtoBuilder todaySalesCount(long todaySalesCount) { this.todaySalesCount = todaySalesCount; return this; }
        public DashboardSummaryDtoBuilder totalLifetimeSales(BigDecimal totalLifetimeSales) { this.totalLifetimeSales = totalLifetimeSales; return this; }
        public DashboardSummaryDtoBuilder totalPurchaseOrdersCount(long totalPurchaseOrdersCount) { this.totalPurchaseOrdersCount = totalPurchaseOrdersCount; return this; }
        public DashboardSummaryDtoBuilder pendingPurchaseOrdersCount(long pendingPurchaseOrdersCount) { this.pendingPurchaseOrdersCount = pendingPurchaseOrdersCount; return this; }

        public DashboardSummaryDto build() {
            return new DashboardSummaryDto(totalProducts, totalCategories, totalSuppliers, totalStockValue, lowStockProductsCount, outOfStockProductsCount, todaySalesRevenue, todaySalesCount, totalLifetimeSales, totalPurchaseOrdersCount, pendingPurchaseOrdersCount);
        }
    }
}
