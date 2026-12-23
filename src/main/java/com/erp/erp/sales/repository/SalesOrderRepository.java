package com.erp.erp.sales.repository;


import com.erp.erp.sales.entity.SalesOrder;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface SalesOrderRepository extends JpaRepository<SalesOrder, Long> {
    @Override
    @EntityGraph(attributePaths = {"customer", "warehouse"})
    Page<SalesOrder> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "warehouse", "createdBy", "lines", "lines.product"})
    Optional<SalesOrder> findWithLinesById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<SalesOrder> findLockedById(Long id);
}
