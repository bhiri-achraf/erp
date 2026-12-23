package com.erp.erp.purchase.dto;

import com.erp.erp.common.money.InvoiceStatus;
import com.erp.erp.purchase.entity.SupplierBill;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record SupplierBillResponse(
        Long id,
        String number,
        Long purchaseOrderId,
        String orderNumber,
        Long supplierId,
        String supplierName,
        String supplierReference,
        LocalDate billDate,
        LocalDate dueDate,
        BigDecimal subtotal,
        BigDecimal taxTotal,
        BigDecimal total,
        BigDecimal amountPaid,
        BigDecimal remaining,
        InvoiceStatus status,
        boolean overdue,
        String notes,
        Instant cancelledAt,
        String createdBy,
        Instant createdAt,
        List<SupplierBillLineResponse> lines
) {
    public static SupplierBillResponse from(SupplierBill bill) {
        return new SupplierBillResponse(
                bill.getId(),
                bill.getNumber(),
                bill.getPurchaseOrder().getId(),
                bill.getPurchaseOrder().getNumber(),
                bill.getSupplier().getId(),
                bill.getSupplier().getName(),
                bill.getSupplierReference(),
                bill.getBillDate(),
                bill.getDueDate(),
                bill.getSubtotal(),
                bill.getTaxTotal(),
                bill.getTotal(),
                bill.getAmountPaid(),
                bill.getRemaining(),
                bill.getStatus(),
                bill.isOverdue(),
                bill.getNotes(),
                bill.getCancelledAt(),
                bill.getCreatedBy().getFullName(),
                bill.getCreatedAt(),
                bill.getLines().stream().map(SupplierBillLineResponse::from).toList()
        );
    }
}
