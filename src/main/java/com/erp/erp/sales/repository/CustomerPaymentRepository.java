package com.erp.erp.sales.repository;

import com.erp.erp.sales.entity.CustomerPayment;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface CustomerPaymentRepository extends JpaRepository<CustomerPayment, Long> {
    @Override
    @EntityGraph(attributePaths = {"customer"})
    Page<CustomerPayment> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "createdBy", "lines.customerInvoice"})
    Optional<CustomerPayment> findWithLinesById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<CustomerPayment> findLockedById(Long id);
}
