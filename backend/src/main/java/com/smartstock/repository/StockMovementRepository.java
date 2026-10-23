package com.smartstock.repository;

import com.smartstock.entity.MovementType;
import com.smartstock.entity.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {

    List<StockMovement> findByProductIdOrderByTimestampDesc(Long productId);

    List<StockMovement> findByTypeOrderByTimestampDesc(MovementType type);

    @Query("SELECT sm FROM StockMovement sm WHERE " +
           "(:productId IS NULL OR sm.product.id = :productId) AND " +
           "(:type IS NULL OR sm.type = :type) AND " +
           "(:startDate IS NULL OR sm.timestamp >= :startDate) AND " +
           "(:endDate IS NULL OR sm.timestamp <= :endDate) " +
           "ORDER BY sm.timestamp DESC")
    List<StockMovement> filterMovements(@Param("productId") Long productId,
                                        @Param("type") MovementType type,
                                        @Param("startDate") LocalDateTime startDate,
                                        @Param("endDate") LocalDateTime endDate);

    List<StockMovement> findTop20ByOrderByTimestampDesc();
}
