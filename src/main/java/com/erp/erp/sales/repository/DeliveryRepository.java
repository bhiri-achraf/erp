package com.erp.erp.sales.repository;

import com.erp.erp.sales.entity.Delivery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    @Override
    @EntityGraph(attributePaths = {"salesOrder.customer", "salesOrder.warehouse", "createdBy"})
    Page<Delivery> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"salesOrder.customer", "salesOrder.warehouse", "createdBy"})
    List<Delivery> findBySalesOrderIdOrderById(Long salesOrderId);

    @EntityGraph(attributePaths = {"salesOrder.customer", "salesOrder.warehouse", "createdBy",
            "lines.salesOrderLine.product"})
    Optional<Delivery> findWithLinesById(Long id);
}
