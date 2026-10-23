package com.smartstock.repository;

import com.smartstock.entity.POStatus;
import com.smartstock.entity.PurchaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {

    Optional<PurchaseOrder> findByPoNumber(String poNumber);

    List<PurchaseOrder> findBySupplierId(Long supplierId);

    List<PurchaseOrder> findByStatus(POStatus status);

    long countByStatus(POStatus status);

    @Query("SELECT po FROM PurchaseOrder po WHERE " +
           "LOWER(po.poNumber) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(po.supplier.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<PurchaseOrder> searchPurchaseOrders(@Param("query") String query);
}
