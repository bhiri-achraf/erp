package com.erp.erp.purchase.repository;


import com.erp.erp.purchase.entity.PurchaseOrder;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    @Override
    @EntityGraph(attributePaths = {"supplier", "warehouse"})
    Page<PurchaseOrder> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"supplier", "warehouse", "createdBy", "lines", "lines.product"})
    Optional<PurchaseOrder> findWithLinesById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PurchaseOrder> findLockedById(Long id);
}
