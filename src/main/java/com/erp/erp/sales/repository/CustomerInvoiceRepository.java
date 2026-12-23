package com.erp.erp.sales.repository;

import com.erp.erp.dashboard.dto.AmountDue;
import com.erp.erp.sales.entity.CustomerInvoice;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface CustomerInvoiceRepository
        extends JpaRepository<CustomerInvoice, Long>, JpaSpecificationExecutor<CustomerInvoice> {
    @Override
    @EntityGraph(attributePaths = {"salesOrder"})
    Page<CustomerInvoice> findAll(Specification<CustomerInvoice> filters, Pageable pageable);

    @EntityGraph(attributePaths = {"salesOrder", "createdBy", "lines.salesOrderLine.product"})
    Optional<CustomerInvoice> findWithLinesById(Long id);

    @EntityGraph(attributePaths = {"salesOrder"})
    List<CustomerInvoice> findBySalesOrderIdOrderById(Long salesOrderId);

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

    // before = the first day we don't want
    @Query("""
            select coalesce(sum(i.subtotal), 0) from CustomerInvoice i
            where i.issueDate >= :from and i.issueDate < :before
            """)
    BigDecimal sumSubtotal(LocalDate from, LocalDate before);

    @Query("""
            select new com.erp.erp.dashboard.dto.AmountDue(
                count(i), coalesce(sum(i.total - i.amountPaid - i.amountCredited + i.amountRefunded), 0))
            from CustomerInvoice i
            where i.dueDate < :today and i.amountPaid + i.amountCredited - i.amountRefunded < i.total
            """)
    AmountDue sumLate(LocalDate today);

    @EntityGraph(attributePaths = {"salesOrder"})
    @Query("""
            select i from CustomerInvoice i
            where i.dueDate < :today and i.amountPaid + i.amountCredited - i.amountRefunded < i.total
            order by i.dueDate, i.id
            """)
    List<CustomerInvoice> findLate(LocalDate today, Limit limit);
}
