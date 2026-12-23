package com.erp.erp.sales.repository;

import com.erp.erp.sales.dto.InvoicePayment;
import com.erp.erp.sales.entity.CustomerPayment;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CustomerPaymentRepository extends JpaRepository<CustomerPayment, Long> {
    @Override
    @EntityGraph(attributePaths = {"customer"})
    Page<CustomerPayment> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "createdBy", "lines.customerInvoice"})
    Optional<CustomerPayment> findWithLinesById(Long id);

    // from the lines: one payment can pay several invoices, and we want the part of this one
    @Query("""
            select new com.erp.erp.sales.dto.InvoicePayment(
                p.id, p.number, p.paymentDate, p.method, l.amount, p.cancelledAt)
            from CustomerPaymentLine l
            join l.customerPayment p
            where l.customerInvoice.id = :invoiceId
            order by p.id
            """)
    List<InvoicePayment> findByInvoice(Long invoiceId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<CustomerPayment> findLockedById(Long id);
}
