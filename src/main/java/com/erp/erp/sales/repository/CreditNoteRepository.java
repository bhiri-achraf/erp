package com.erp.erp.sales.repository;

import com.erp.erp.sales.entity.CreditNote;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CreditNoteRepository extends JpaRepository<CreditNote, Long> {
    @Override
    @EntityGraph(attributePaths = {"customerInvoice"})
    Page<CreditNote> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"customerInvoice", "createdBy", "lines.customerInvoiceLine.salesOrderLine.product"})
    Optional<CreditNote> findWithLinesById(Long id);
}
