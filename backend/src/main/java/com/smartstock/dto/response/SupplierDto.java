package com.smartstock.dto.response;

import com.smartstock.entity.SupplierStatus;
import java.time.LocalDateTime;

public class SupplierDto {
    private Long id;
    private String name;
    private String contactPerson;
    private String email;
    private String phone;
    private String address;
    private SupplierStatus status;
    private LocalDateTime createdAt;

    public SupplierDto() {}

    public SupplierDto(Long id, String name, String contactPerson, String email, String phone, String address, SupplierStatus status, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.contactPerson = contactPerson;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getContactPerson() { return contactPerson; }
    public void setContactPerson(String contactPerson) { this.contactPerson = contactPerson; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public SupplierStatus getStatus() { return status; }
    public void setStatus(SupplierStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static SupplierDtoBuilder builder() { return new SupplierDtoBuilder(); }

    public static class SupplierDtoBuilder {
        private Long id;
        private String name;
        private String contactPerson;
        private String email;
        private String phone;
        private String address;
        private SupplierStatus status;
        private LocalDateTime createdAt;

        public SupplierDtoBuilder id(Long id) { this.id = id; return this; }
        public SupplierDtoBuilder name(String name) { this.name = name; return this; }
        public SupplierDtoBuilder contactPerson(String contactPerson) { this.contactPerson = contactPerson; return this; }
        public SupplierDtoBuilder email(String email) { this.email = email; return this; }
        public SupplierDtoBuilder phone(String phone) { this.phone = phone; return this; }
        public SupplierDtoBuilder address(String address) { this.address = address; return this; }
        public SupplierDtoBuilder status(SupplierStatus status) { this.status = status; return this; }
        public SupplierDtoBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public SupplierDto build() {
            return new SupplierDto(id, name, contactPerson, email, phone, address, status, createdAt);
        }
    }
}
