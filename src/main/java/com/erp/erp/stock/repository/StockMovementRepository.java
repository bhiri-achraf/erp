package com.erp.erp.stock.repository;

import com.erp.erp.stock.entity.StockLevel;
import com.erp.erp.stock.entity.StockMovement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
    @Override
    @EntityGraph(attributePaths = {"product", "warehouse","createdBy"})
    Page<StockMovement> findAll(Pageable pageable);

    Optional<StockMovement> findByDeliveryLineId(Long deliveryLineId);
}
