package com.smartstock.service.impl;

import com.smartstock.dto.request.SupplierRequest;
import com.smartstock.dto.response.PurchaseOrderDto;
import com.smartstock.dto.response.SupplierDto;
import com.smartstock.entity.Supplier;
import com.smartstock.entity.SupplierStatus;
import com.smartstock.exception.DuplicateResourceException;
import com.smartstock.exception.ResourceNotFoundException;
import com.smartstock.mapper.EntityMapper;
import com.smartstock.repository.PurchaseOrderRepository;
import com.smartstock.repository.SupplierRepository;
import com.smartstock.service.SupplierService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@SuppressWarnings("null")
public class SupplierServiceImpl implements SupplierService {

    private final SupplierRepository supplierRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final EntityMapper entityMapper;

    public SupplierServiceImpl(SupplierRepository supplierRepository, PurchaseOrderRepository purchaseOrderRepository, EntityMapper entityMapper) {
        this.supplierRepository = supplierRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.entityMapper = entityMapper;
    }

    @Override
    @Transactional
    public SupplierDto createSupplier(SupplierRequest request) {
        if (supplierRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("Supplier", "name", request.getName());
        }

        Supplier supplier = Supplier.builder()
                .name(request.getName())
                .contactPerson(request.getContactPerson())
                .email(request.getEmail())
                .phone(request.getPhone())
                .address(request.getAddress())
                .status(request.getStatus() != null ? request.getStatus() : SupplierStatus.ACTIVE)
                .build();

        Supplier savedSupplier = supplierRepository.save(supplier);
        return entityMapper.toSupplierDto(savedSupplier);
    }

    @Override
    @Transactional
    public SupplierDto updateSupplier(Long id, SupplierRequest request) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier", "id", id));

        if (!supplier.getName().equalsIgnoreCase(request.getName()) && supplierRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("Supplier", "name", request.getName());
        }

        supplier.setName(request.getName());
        supplier.setContactPerson(request.getContactPerson());
        supplier.setEmail(request.getEmail());
        supplier.setPhone(request.getPhone());
        supplier.setAddress(request.getAddress());
        if (request.getStatus() != null) {
            supplier.setStatus(request.getStatus());
        }

        Supplier updatedSupplier = supplierRepository.save(supplier);
        return entityMapper.toSupplierDto(updatedSupplier);
    }

    @Override
    public SupplierDto getSupplierById(Long id) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier", "id", id));
        return entityMapper.toSupplierDto(supplier);
    }

    @Override
    public List<SupplierDto> getAllSuppliers() {
        return supplierRepository.findAll().stream()
                .map(entityMapper::toSupplierDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<SupplierDto> searchSuppliers(String query) {
        if (!StringUtils.hasText(query)) {
            return getAllSuppliers();
        }
        return supplierRepository.searchSuppliers(query).stream()
                .map(entityMapper::toSupplierDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteSupplier(Long id) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier", "id", id));
        supplierRepository.delete(supplier);
    }

    @Override
    public List<PurchaseOrderDto> getSupplierPurchaseOrders(Long supplierId) {
        getSupplierById(supplierId);
        return purchaseOrderRepository.findBySupplierId(supplierId).stream()
                .map(entityMapper::toPurchaseOrderDto)
                .collect(Collectors.toList());
    }
}
