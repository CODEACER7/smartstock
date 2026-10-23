package com.smartstock.dto.response;

import java.math.BigDecimal;
import java.util.List;

public class ChartDataDto {

    private List<DailySalesPoint> salesTrend;
    private List<CategorySalesPoint> salesByCategory;
    private List<TopProductPoint> topProducts;
    private List<StockStatusPoint> stockStatusDistribution;

    public ChartDataDto() {
    }

    public ChartDataDto(List<DailySalesPoint> salesTrend, List<CategorySalesPoint> salesByCategory, List<TopProductPoint> topProducts, List<StockStatusPoint> stockStatusDistribution) {
        this.salesTrend = salesTrend;
        this.salesByCategory = salesByCategory;
        this.topProducts = topProducts;
        this.stockStatusDistribution = stockStatusDistribution;
    }

    public List<DailySalesPoint> getSalesTrend() {
        return salesTrend;
    }

    public void setSalesTrend(List<DailySalesPoint> salesTrend) {
        this.salesTrend = salesTrend;
    }

    public List<CategorySalesPoint> getSalesByCategory() {
        return salesByCategory;
    }

    public void setSalesByCategory(List<CategorySalesPoint> salesByCategory) {
        this.salesByCategory = salesByCategory;
    }

    public List<TopProductPoint> getTopProducts() {
        return topProducts;
    }

    public void setTopProducts(List<TopProductPoint> topProducts) {
        this.topProducts = topProducts;
    }

    public List<StockStatusPoint> getStockStatusDistribution() {
        return stockStatusDistribution;
    }

    public void setStockStatusDistribution(List<StockStatusPoint> stockStatusDistribution) {
        this.stockStatusDistribution = stockStatusDistribution;
    }

    public static ChartDataDtoBuilder builder() {
        return new ChartDataDtoBuilder();
    }

    public static class ChartDataDtoBuilder {
        private List<DailySalesPoint> salesTrend;
        private List<CategorySalesPoint> salesByCategory;
        private List<TopProductPoint> topProducts;
        private List<StockStatusPoint> stockStatusDistribution;

        public ChartDataDtoBuilder salesTrend(List<DailySalesPoint> salesTrend) {
            this.salesTrend = salesTrend;
            return this;
        }

        public ChartDataDtoBuilder salesByCategory(List<CategorySalesPoint> salesByCategory) {
            this.salesByCategory = salesByCategory;
            return this;
        }

        public ChartDataDtoBuilder topProducts(List<TopProductPoint> topProducts) {
            this.topProducts = topProducts;
            return this;
        }

        public ChartDataDtoBuilder stockStatusDistribution(List<StockStatusPoint> stockStatusDistribution) {
            this.stockStatusDistribution = stockStatusDistribution;
            return this;
        }

        public ChartDataDto build() {
            return new ChartDataDto(salesTrend, salesByCategory, topProducts, stockStatusDistribution);
        }
    }

    public static class DailySalesPoint {
        private String date;
        private BigDecimal sales;
        private long count;

        public DailySalesPoint() {
        }

        public DailySalesPoint(String date, BigDecimal sales, long count) {
            this.date = date;
            this.sales = sales;
            this.count = count;
        }

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public BigDecimal getSales() {
            return sales;
        }

        public void setSales(BigDecimal sales) {
            this.sales = sales;
        }

        public long getCount() {
            return count;
        }

        public void setCount(long count) {
            this.count = count;
        }
    }

    public static class CategorySalesPoint {
        private String categoryName;
        private BigDecimal totalSales;
        private long productCount;

        public CategorySalesPoint() {
        }

        public CategorySalesPoint(String categoryName, BigDecimal totalSales, long productCount) {
            this.categoryName = categoryName;
            this.totalSales = totalSales;
            this.productCount = productCount;
        }

        public String getCategoryName() {
            return categoryName;
        }

        public void setCategoryName(String categoryName) {
            this.categoryName = categoryName;
        }

        public BigDecimal getTotalSales() {
            return totalSales;
        }

        public void setTotalSales(BigDecimal totalSales) {
            this.totalSales = totalSales;
        }

        public long getProductCount() {
            return productCount;
        }

        public void setProductCount(long productCount) {
            this.productCount = productCount;
        }
    }

    public static class TopProductPoint {
        private String productName;
        private long quantitySold;
        private BigDecimal totalRevenue;

        public TopProductPoint() {
        }

        public TopProductPoint(String productName, long quantitySold, BigDecimal totalRevenue) {
            this.productName = productName;
            this.quantitySold = quantitySold;
            this.totalRevenue = totalRevenue;
        }

        public String getProductName() {
            return productName;
        }

        public void setProductName(String productName) {
            this.productName = productName;
        }

        public long getQuantitySold() {
            return quantitySold;
        }

        public void setQuantitySold(long quantitySold) {
            this.quantitySold = quantitySold;
        }

        public BigDecimal getTotalRevenue() {
            return totalRevenue;
        }

        public void setTotalRevenue(BigDecimal totalRevenue) {
            this.totalRevenue = totalRevenue;
        }
    }

    public static class StockStatusPoint {
        private String status;
        private long count;

        public StockStatusPoint() {
        }

        public StockStatusPoint(String status, long count) {
            this.status = status;
            this.count = count;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public long getCount() {
            return count;
        }

        public void setCount(long count) {
            this.count = count;
        }
    }
}

