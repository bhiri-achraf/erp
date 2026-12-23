package com.erp.erp.sales.repository;

import com.erp.erp.sales.entity.CustomerInvoice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerInvoiceRepository extends JpaRepository<CustomerInvoice, Long> {
    @Override
    @EntityGraph(attributePaths = {"salesOrder"})
    Page<CustomerInvoice> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"salesOrder", "createdBy", "lines.salesOrderLine.product"})
    Optional<CustomerInvoice> findWithLinesById(Long id);
}
