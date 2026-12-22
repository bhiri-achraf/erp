package com.erp.erp.stock.repository;

import com.erp.erp.stock.entity.StockLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.Optional;

public interface StockLevelRepository extends JpaRepository<StockLevel, Long > {
    Optional<StockLevel> findByProductIdAndWarehouseId(Long productId,Long warehouseId);

    @Override
    @EntityGraph(attributePaths = {"product", "warehouse"})
    Page<StockLevel> findAll(Pageable pageable);

    @Query("select coalesce(sum(l.quantityOnHand), 0) from StockLevel l where l.product.id = :productId")
    BigDecimal totalOnHand(Long productId);

}
