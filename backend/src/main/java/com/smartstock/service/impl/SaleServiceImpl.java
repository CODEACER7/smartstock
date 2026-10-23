package com.smartstock.service.impl;

import com.smartstock.dto.request.SaleItemRequest;
import com.smartstock.dto.request.SaleRequest;
import com.smartstock.dto.response.SaleDto;
import com.smartstock.entity.*;
import com.smartstock.exception.InsufficientStockException;
import com.smartstock.exception.InvalidOperationException;
import com.smartstock.exception.ResourceNotFoundException;
import com.smartstock.mapper.EntityMapper;
import com.smartstock.repository.ProductRepository;
import com.smartstock.repository.SaleRepository;
import com.smartstock.repository.StockMovementRepository;
import com.smartstock.repository.UserRepository;
import com.smartstock.service.SaleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@SuppressWarnings("null")
public class SaleServiceImpl implements SaleService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final StockMovementRepository stockMovementRepository;
    private final EntityMapper entityMapper;

    public SaleServiceImpl(SaleRepository saleRepository, ProductRepository productRepository, UserRepository userRepository, StockMovementRepository stockMovementRepository, EntityMapper entityMapper) {
        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.stockMovementRepository = stockMovementRepository;
        this.entityMapper = entityMapper;
    }

    @Override
    @Transactional
    public SaleDto createSale(SaleRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new InvalidOperationException("Sale must contain at least one item");
        }

        List<Product> productsToUpdate = new ArrayList<>();
        List<Integer> quantities = new ArrayList<>();
        List<BigDecimal> unitPrices = new ArrayList<>();

        for (SaleItemRequest itemReq : request.getItems()) {
            if (itemReq.getQuantity() == null || itemReq.getQuantity() <= 0) {
                throw new InvalidOperationException("Item quantity must be positive");
            }

            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product", "id", itemReq.getProductId()));

            if (!Boolean.TRUE.equals(product.getActive())) {
                throw new InvalidOperationException("Product '" + product.getName() + "' is inactive and cannot be sold");
            }

            if (product.getStockQuantity() < itemReq.getQuantity()) {
                throw new InsufficientStockException(product.getName(), product.getStockQuantity(), itemReq.getQuantity());
            }

            BigDecimal unitPrice = itemReq.getUnitPrice() != null ? itemReq.getUnitPrice() : product.getPrice();

            productsToUpdate.add(product);
            quantities.add(itemReq.getQuantity());
            unitPrices.add(unitPrice);
        }

        String invoiceNumber = "INV-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-" +
                UUID.randomUUID().toString().substring(0, 4).toUpperCase();

        Sale sale = Sale.builder()
                .invoiceNumber(invoiceNumber)
                .saleDate(LocalDateTime.now())
                .customerName(StringUtils.hasText(request.getCustomerName()) ? request.getCustomerName() : "Walk-in Customer")
                .customerContact(request.getCustomerContact())
                .user(user)
                .totalAmount(BigDecimal.ZERO)
                .build();

        BigDecimal grandTotal = BigDecimal.ZERO;

        for (int i = 0; i < productsToUpdate.size(); i++) {
            Product product = productsToUpdate.get(i);
            int qty = quantities.get(i);
            BigDecimal price = unitPrices.get(i);

            int previousStock = product.getStockQuantity();
            int newStock = previousStock - qty;

            product.setStockQuantity(newStock);
            productRepository.save(product);

            BigDecimal subtotal = price.multiply(BigDecimal.valueOf(qty));
            grandTotal = grandTotal.add(subtotal);

            SaleItem saleItem = SaleItem.builder()
                    .product(product)
                    .quantity(qty)
                    .unitPrice(price)
                    .subtotal(subtotal)
                    .build();
            sale.addItem(saleItem);

            StockMovement movement = StockMovement.builder()
                    .product(product)
                    .type(MovementType.SALE)
                    .quantity(qty)
                    .previousStock(previousStock)
                    .newStock(newStock)
                    .referenceNumber(invoiceNumber)
                    .createdBy(user)
                    .timestamp(LocalDateTime.now())
                    .notes("Sale invoice #" + invoiceNumber)
                    .build();

            stockMovementRepository.save(movement);
        }

        sale.setTotalAmount(grandTotal);
        Sale savedSale = saleRepository.save(sale);
        return entityMapper.toSaleDto(savedSale);
    }

    @Override
    public SaleDto getSaleById(Long id) {
        Sale sale = saleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sale", "id", id));
        return entityMapper.toSaleDto(sale);
    }

    @Override
    public SaleDto getSaleByInvoiceNumber(String invoiceNumber) {
        Sale sale = saleRepository.findByInvoiceNumber(invoiceNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Sale", "Invoice Number", invoiceNumber));
        return entityMapper.toSaleDto(sale);
    }

    @Override
    public List<SaleDto> getAllSales() {
        return saleRepository.findAll().stream()
                .map(entityMapper::toSaleDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<SaleDto> searchSales(String query) {
        if (!StringUtils.hasText(query)) {
            return getAllSales();
        }
        return saleRepository.searchSales(query).stream()
                .map(entityMapper::toSaleDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<SaleDto> getSalesByUser(Long userId) {
        return saleRepository.findByUserId(userId).stream()
                .map(entityMapper::toSaleDto)
                .collect(Collectors.toList());
    }
}
