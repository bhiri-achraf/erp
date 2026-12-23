package com.erp.erp.sales.repository;

import com.erp.erp.sales.entity.CustomerReturn;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerReturnRepository extends JpaRepository<CustomerReturn, Long> {
    @Override
    @EntityGraph(attributePaths = {"delivery.salesOrder.customer", "delivery.salesOrder.warehouse"})
    Page<CustomerReturn> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"delivery.salesOrder.customer", "delivery.salesOrder.warehouse"})
    List<CustomerReturn> findByDeliverySalesOrderIdOrderById(Long salesOrderId);

    @EntityGraph(attributePaths = {"delivery.salesOrder.customer", "delivery.salesOrder.warehouse", "createdBy",
            "lines.deliveryLine.salesOrderLine.product"})
    Optional<CustomerReturn> findWithLinesById(Long id);
}
