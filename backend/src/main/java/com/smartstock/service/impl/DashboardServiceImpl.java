package com.smartstock.service.impl;

import com.smartstock.dto.response.ChartDataDto;
import com.smartstock.dto.response.DashboardSummaryDto;
import com.smartstock.entity.POStatus;
import com.smartstock.entity.Product;
import com.smartstock.entity.Sale;
import com.smartstock.entity.SaleItem;
import com.smartstock.repository.*;
import com.smartstock.service.DashboardService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardServiceImpl implements DashboardService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final SaleRepository saleRepository;

    public DashboardServiceImpl(ProductRepository productRepository, CategoryRepository categoryRepository, SupplierRepository supplierRepository, PurchaseOrderRepository purchaseOrderRepository, SaleRepository saleRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.saleRepository = saleRepository;
    }

    @Override
    public DashboardSummaryDto getDashboardSummary() {
        long totalProducts = productRepository.count();
        long totalCategories = categoryRepository.count();
        long totalSuppliers = supplierRepository.count();

        BigDecimal totalStockValue = productRepository.calculateTotalStockValue();
        if (totalStockValue == null) {
            totalStockValue = BigDecimal.ZERO;
        }

        long lowStockCount = productRepository.countLowStockProducts();
        long outOfStockCount = productRepository.countOutOfStockProducts();

        LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime endOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

        List<Sale> todaySales = saleRepository.findSalesBetweenDates(startOfDay, endOfDay);
        BigDecimal todayRevenue = BigDecimal.ZERO;
        for (Sale sale : todaySales) {
            if (sale.getTotalAmount() != null) {
                todayRevenue = todayRevenue.add(sale.getTotalAmount());
            }
        }

        BigDecimal lifetimeSales = saleRepository.calculateTotalLifetimeRevenue();
        if (lifetimeSales == null) {
            lifetimeSales = BigDecimal.ZERO;
        }

        long totalPO = purchaseOrderRepository.count();
        long pendingPO = purchaseOrderRepository.countByStatus(POStatus.ORDERED) +
                purchaseOrderRepository.countByStatus(POStatus.DRAFT);

        return DashboardSummaryDto.builder()
                .totalProducts(totalProducts)
                .totalCategories(totalCategories)
                .totalSuppliers(totalSuppliers)
                .totalStockValue(totalStockValue)
                .lowStockProductsCount(lowStockCount)
                .outOfStockProductsCount(outOfStockCount)
                .todaySalesRevenue(todayRevenue)
                .todaySalesCount(todaySales.size())
                .totalLifetimeSales(lifetimeSales)
                .totalPurchaseOrdersCount(totalPO)
                .pendingPurchaseOrdersCount(pendingPO)
                .build();
    }

    @Override
    public ChartDataDto getChartData() {
        List<ChartDataDto.DailySalesPoint> salesTrend = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd");

        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime start = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime end = LocalDateTime.of(date, LocalTime.MAX);

            List<Sale> salesOnDate = saleRepository.findSalesBetweenDates(start, end);
            BigDecimal totalRev = BigDecimal.ZERO;
            for (Sale sale : salesOnDate) {
                if (sale.getTotalAmount() != null) {
                    totalRev = totalRev.add(sale.getTotalAmount());
                }
            }

            salesTrend.add(new ChartDataDto.DailySalesPoint(
                    date.format(formatter),
                    totalRev,
                    salesOnDate.size()
            ));
        }

        List<Product> allProducts = productRepository.findAll();
        Map<String, Long> categoryProductCounts = allProducts.stream()
                .collect(Collectors.groupingBy(p -> p.getCategory().getName(), Collectors.counting()));

        List<Sale> allSales = saleRepository.findAll();
        Map<String, BigDecimal> categorySalesRevenue = new HashMap<>();

        for (Sale sale : allSales) {
            for (SaleItem item : sale.getItems()) {
                String catName = item.getProduct().getCategory().getName();
                categorySalesRevenue.put(catName,
                        categorySalesRevenue.getOrDefault(catName, BigDecimal.ZERO).add(item.getSubtotal()));
            }
        }

        List<ChartDataDto.CategorySalesPoint> salesByCategory = new ArrayList<>();
        categoryRepository.findAll().forEach(cat -> {
            String name = cat.getName();
            BigDecimal rev = categorySalesRevenue.getOrDefault(name, BigDecimal.ZERO);
            long prodCount = categoryProductCounts.getOrDefault(name, 0L);
            salesByCategory.add(new ChartDataDto.CategorySalesPoint(name, rev, prodCount));
        });

        Map<Product, Long> productQuantityMap = new HashMap<>();
        Map<Product, BigDecimal> productRevenueMap = new HashMap<>();

        for (Sale sale : allSales) {
            for (SaleItem item : sale.getItems()) {
                Product p = item.getProduct();
                productQuantityMap.put(p, productQuantityMap.getOrDefault(p, 0L) + item.getQuantity());
                productRevenueMap.put(p, productRevenueMap.getOrDefault(p, BigDecimal.ZERO).add(item.getSubtotal()));
            }
        }

        List<ChartDataDto.TopProductPoint> topProducts = productQuantityMap.entrySet().stream()
                .sorted((e1, e2) -> Long.compare(e2.getValue(), e1.getValue()))
                .limit(5)
                .map(e -> new ChartDataDto.TopProductPoint(
                        e.getKey().getName(),
                        e.getValue(),
                        productRevenueMap.getOrDefault(e.getKey(), BigDecimal.ZERO)
                ))
                .collect(Collectors.toList());

        long inStockCount = 0;
        long lowStockCount = 0;
        long outOfStockCount = 0;
        for (Product p : allProducts) {
            if (p.isOutOfStock()) {
                outOfStockCount++;
            } else if (p.isLowStock()) {
                lowStockCount++;
            } else {
                inStockCount++;
            }
        }

        List<ChartDataDto.StockStatusPoint> stockStatusDistribution = Arrays.asList(
                new ChartDataDto.StockStatusPoint("IN_STOCK", inStockCount),
                new ChartDataDto.StockStatusPoint("LOW_STOCK", lowStockCount),
                new ChartDataDto.StockStatusPoint("OUT_OF_STOCK", outOfStockCount)
        );

        return ChartDataDto.builder()
                .salesTrend(salesTrend)
                .salesByCategory(salesByCategory)
                .topProducts(topProducts)
                .stockStatusDistribution(stockStatusDistribution)
                .build();
    }
}
