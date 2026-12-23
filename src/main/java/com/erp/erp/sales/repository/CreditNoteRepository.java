package com.erp.erp.sales.repository;

import com.erp.erp.sales.entity.CreditNote;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface CreditNoteRepository extends JpaRepository<CreditNote, Long> {
    @Override
    @EntityGraph(attributePaths = {"customerInvoice"})
    Page<CreditNote> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"customerInvoice"})
    List<CreditNote> findByCustomerInvoiceIdOrderById(Long invoiceId);

    @EntityGraph(attributePaths = {"customerInvoice", "createdBy", "lines.customerInvoiceLine.salesOrderLine.product"})
    Optional<CreditNote> findWithLinesById(Long id);

    @Query("""
            select coalesce(sum(n.subtotal), 0) from CreditNote n
            where n.issueDate >= :from and n.issueDate < :before
            """)
    BigDecimal sumSubtotal(LocalDate from, LocalDate before);
}
