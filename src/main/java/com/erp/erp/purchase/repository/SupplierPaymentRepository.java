package com.erp.erp.purchase.repository;

import com.erp.erp.purchase.entity.SupplierPayment;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface SupplierPaymentRepository extends JpaRepository<SupplierPayment, Long> {
    @Override
    @EntityGraph(attributePaths = {"supplier"})
    Page<SupplierPayment> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"supplier", "createdBy", "lines.supplierBill"})
    Optional<SupplierPayment> findWithLinesById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<SupplierPayment> findLockedById(Long id);
}
