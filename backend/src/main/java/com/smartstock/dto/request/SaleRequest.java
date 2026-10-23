package com.smartstock.dto.request;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public class SaleRequest {

    private String customerName;
    private String customerContact;

    @NotEmpty(message = "Sale must contain at least one item")
    private List<SaleItemRequest> items;

    public SaleRequest() {}

    public SaleRequest(String customerName, String customerContact, List<SaleItemRequest> items) {
        this.customerName = customerName;
        this.customerContact = customerContact;
        this.items = items;
    }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerContact() { return customerContact; }
    public void setCustomerContact(String customerContact) { this.customerContact = customerContact; }

    public List<SaleItemRequest> getItems() { return items; }
    public void setItems(List<SaleItemRequest> items) { this.items = items; }
}
