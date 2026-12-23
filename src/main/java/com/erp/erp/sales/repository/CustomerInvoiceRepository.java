package com.erp.erp.sales.repository;

import com.erp.erp.sales.entity.CustomerInvoice;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CustomerInvoiceRepository extends JpaRepository<CustomerInvoice, Long> {
    @Override
    @EntityGraph(attributePaths = {"salesOrder"})
    Page<CustomerInvoice> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"salesOrder", "createdBy", "lines.salesOrderLine.product"})
    Optional<CustomerInvoice> findWithLinesById(Long id);

    // what a customer still has to pay, the oldest first
    @EntityGraph(attributePaths = {"salesOrder"})
    @Query("""
            select i from CustomerInvoice i
            where i.salesOrder.customer.id = :customerId and i.amountPaid + i.amountCredited - i.amountRefunded < i.total
            order by i.dueDate, i.id
            """)
    List<CustomerInvoice> findOpen(Long customerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<CustomerInvoice> findLockedById(Long id);
}
