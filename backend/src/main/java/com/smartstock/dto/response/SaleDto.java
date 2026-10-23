package com.smartstock.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class SaleDto {
    private Long id;
    private String invoiceNumber;
    private LocalDateTime saleDate;
    private String customerName;
    private String customerContact;
    private UserDto user;
    private BigDecimal totalAmount;
    private List<SaleItemDto> items;

    public SaleDto() {}

    public SaleDto(Long id, String invoiceNumber, LocalDateTime saleDate, String customerName, String customerContact, UserDto user, BigDecimal totalAmount, List<SaleItemDto> items) {
        this.id = id;
        this.invoiceNumber = invoiceNumber;
        this.saleDate = saleDate;
        this.customerName = customerName;
        this.customerContact = customerContact;
        this.user = user;
        this.totalAmount = totalAmount;
        this.items = items;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }

    public LocalDateTime getSaleDate() { return saleDate; }
    public void setSaleDate(LocalDateTime saleDate) { this.saleDate = saleDate; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerContact() { return customerContact; }
    public void setCustomerContact(String customerContact) { this.customerContact = customerContact; }

    public UserDto getUser() { return user; }
    public void setUser(UserDto user) { this.user = user; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public List<SaleItemDto> getItems() { return items; }
    public void setItems(List<SaleItemDto> items) { this.items = items; }

    public static SaleDtoBuilder builder() { return new SaleDtoBuilder(); }

    public static class SaleDtoBuilder {
        private Long id;
        private String invoiceNumber;
        private LocalDateTime saleDate;
        private String customerName;
        private String customerContact;
        private UserDto user;
        private BigDecimal totalAmount;
        private List<SaleItemDto> items;

        public SaleDtoBuilder id(Long id) { this.id = id; return this; }
        public SaleDtoBuilder invoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; return this; }
        public SaleDtoBuilder saleDate(LocalDateTime saleDate) { this.saleDate = saleDate; return this; }
        public SaleDtoBuilder customerName(String customerName) { this.customerName = customerName; return this; }
        public SaleDtoBuilder customerContact(String customerContact) { this.customerContact = customerContact; return this; }
        public SaleDtoBuilder user(UserDto user) { this.user = user; return this; }
        public SaleDtoBuilder totalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; return this; }
        public SaleDtoBuilder items(List<SaleItemDto> items) { this.items = items; return this; }

        public SaleDto build() {
            return new SaleDto(id, invoiceNumber, saleDate, customerName, customerContact, user, totalAmount, items);
        }
    }
}
