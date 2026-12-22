package com.erp.erp.purchase.dto;

import com.erp.erp.purchase.entity.PurchaseOrder;
import com.erp.erp.purchase.entity.PurchaseStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PurchaseOrderSummary(
        Long id,
        String number,
        String supplierName,
        String warehouseName,
        PurchaseStatus status,
        LocalDate orderDate,
        LocalDate expectedDate,
        BigDecimal total
) {
    public static PurchaseOrderSummary from(PurchaseOrder order) {
        return new PurchaseOrderSummary(
                order.getId(),
                order.getNumber(),
                order.getSupplier().getName(),
                order.getWarehouse().getName(),
                order.getStatus(),
                order.getOrderDate(),
                order.getExpectedDate(),
                order.getTotal()
        );
    }
}