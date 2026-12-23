package com.erp.erp.purchase.repository;

import com.erp.erp.purchase.entity.SupplierBill;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface SupplierBillRepository extends JpaRepository<SupplierBill, Long> {
    @Override
    @EntityGraph(attributePaths = {"purchaseOrder", "supplier"})
    Page<SupplierBill> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"purchaseOrder", "supplier", "createdBy", "lines.purchaseOrderLine.product"})
    Optional<SupplierBill> findWithLinesById(Long id);

    // what we still have to pay to a supplier, the oldest first
    @EntityGraph(attributePaths = {"purchaseOrder", "supplier"})
    @Query("""
            select b from SupplierBill b
            where b.supplier.id = :supplierId and b.cancelledAt is null and b.amountPaid < b.total
            order by b.dueDate, b.id
            """)
    List<SupplierBill> findOpen(Long supplierId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<SupplierBill> findLockedById(Long id);

    boolean existsBySupplierIdAndSupplierReferenceAndCancelledAtIsNull(Long supplierId, String supplierReference);
}
