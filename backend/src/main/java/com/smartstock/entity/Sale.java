package com.smartstock.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sales", indexes = {
        @Index(name = "idx_sales_invoice_number", columnList = "invoice_number")
})
public class Sale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "invoice_number", nullable = false, unique = true, length = 50)
    private String invoiceNumber;

    @Column(name = "sale_date", nullable = false)
    private LocalDateTime saleDate;

    @Column(name = "customer_name", length = 100)
    private String customerName;

    @Column(name = "customer_contact", length = 100)
    private String customerContact;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @OneToMany(mappedBy = "sale", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SaleItem> items = new ArrayList<>();

    public Sale() {}

    public Sale(Long id, String invoiceNumber, LocalDateTime saleDate, String customerName, String customerContact, User user, BigDecimal totalAmount, List<SaleItem> items) {
        this.id = id;
        this.invoiceNumber = invoiceNumber;
        this.saleDate = saleDate;
        this.customerName = customerName;
        this.customerContact = customerContact;
        this.user = user;
        this.totalAmount = totalAmount != null ? totalAmount : BigDecimal.ZERO;
        if (items != null) {
            this.items = items;
        }
    }

    @PrePersist
    protected void onCreate() {
        if (saleDate == null) {
            saleDate = LocalDateTime.now();
        }
        if (totalAmount == null) {
            totalAmount = BigDecimal.ZERO;
        }
    }

    public void addItem(SaleItem item) {
        items.add(item);
        item.setSale(this);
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

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public List<SaleItem> getItems() { return items; }
    public void setItems(List<SaleItem> items) { this.items = items; }

    public static SaleBuilder builder() { return new SaleBuilder(); }

    public static class SaleBuilder {
        private Long id;
        private String invoiceNumber;
        private LocalDateTime saleDate;
        private String customerName;
        private String customerContact;
        private User user;
        private BigDecimal totalAmount = BigDecimal.ZERO;
        private List<SaleItem> items = new ArrayList<>();

        public SaleBuilder id(Long id) { this.id = id; return this; }
        public SaleBuilder invoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; return this; }
        public SaleBuilder saleDate(LocalDateTime saleDate) { this.saleDate = saleDate; return this; }
        public SaleBuilder customerName(String customerName) { this.customerName = customerName; return this; }
        public SaleBuilder customerContact(String customerContact) { this.customerContact = customerContact; return this; }
        public SaleBuilder user(User user) { this.user = user; return this; }
        public SaleBuilder totalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; return this; }
        public SaleBuilder items(List<SaleItem> items) { this.items = items; return this; }

        public Sale build() {
            return new Sale(id, invoiceNumber, saleDate, customerName, customerContact, user, totalAmount, items);
        }
    }
}
