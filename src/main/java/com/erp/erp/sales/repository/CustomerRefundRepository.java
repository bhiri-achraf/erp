package com.erp.erp.sales.repository;

import com.erp.erp.sales.entity.CustomerRefund;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface CustomerRefundRepository extends JpaRepository<CustomerRefund, Long> {
    @Override
    @EntityGraph(attributePaths = {"customerInvoice"})
    Page<CustomerRefund> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"customerInvoice"})
    List<CustomerRefund> findByCustomerInvoiceIdOrderById(Long invoiceId);

    @EntityGraph(attributePaths = {"customerInvoice", "createdBy"})
    Optional<CustomerRefund> findDetailById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<CustomerRefund> findLockedById(Long id);
}
