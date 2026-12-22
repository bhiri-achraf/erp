package com.erp.erp.purchase.dto;

import com.erp.erp.purchase.entity.PurchaseOrder;
import com.erp.erp.purchase.entity.PurchaseStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record PurchaseOrderResponse(
        Long id,
        String number,
        PurchaseStatus status,
        Long supplierId,
        String supplierName,
        Long warehouseId,
        String warehouseName,
        LocalDate orderDate,
        LocalDate expectedDate,
        BigDecimal subtotal,
        BigDecimal taxTotal,
        BigDecimal total,
        String notes,
        Instant confirmedAt,
        String createdBy,
        Instant createdAt,
        int lockVersion,
        List<PurchaseOrderLineResponse> lines
) {
    public static PurchaseOrderResponse from(PurchaseOrder order) {
        return new PurchaseOrderResponse(
                order.getId(),
                order.getNumber(),
                order.getStatus(),
                order.getSupplier().getId(),
                order.getSupplier().getName(),
                order.getWarehouse().getId(),
                order.getWarehouse().getName(),
                order.getOrderDate(),
                order.getExpectedDate(),
                order.getSubtotal(),
                order.getTaxTotal(),
                order.getTotal(),
                order.getNotes(),
                order.getConfirmedAt(),
                order.getCreatedBy().getFullName(),
                order.getCreatedAt(),
                order.getLockVersion(),
                order.getLines().stream().map(PurchaseOrderLineResponse::from).toList()
        );
    }
}