package com.erp.erp.purchase.repository;

import com.erp.erp.purchase.entity.GoodsReceipt;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GoodsReceiptRepository extends JpaRepository<GoodsReceipt, Long> {
    @Override
    @EntityGraph(attributePaths = {"purchaseOrder.supplier", "purchaseOrder.warehouse", "createdBy"})
    Page<GoodsReceipt> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"purchaseOrder.supplier", "purchaseOrder.warehouse", "createdBy",
            "lines.purchaseOrderLine.product"})
    Optional<GoodsReceipt> findWithLinesById(Long id);
}
