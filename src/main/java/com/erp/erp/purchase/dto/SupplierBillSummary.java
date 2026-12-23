package com.erp.erp.purchase.dto;

import com.erp.erp.common.money.InvoiceStatus;
import com.erp.erp.purchase.entity.SupplierBill;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

// one row of the list
public record SupplierBillSummary(
        Long id,
        String number,
        Long purchaseOrderId,
        String orderNumber,
        String supplierName,
        String supplierReference,
        LocalDate billDate,
        LocalDate dueDate,
        BigDecimal total,
        BigDecimal amountPaid,
        BigDecimal remaining,
        InvoiceStatus status,
        boolean overdue,
        Instant cancelledAt
) {
    public static SupplierBillSummary from(SupplierBill bill) {
        return new SupplierBillSummary(
                bill.getId(),
                bill.getNumber(),
                bill.getPurchaseOrder().getId(),
                bill.getPurchaseOrder().getNumber(),
                bill.getSupplier().getName(),
                bill.getSupplierReference(),
                bill.getBillDate(),
                bill.getDueDate(),
                bill.getTotal(),
                bill.getAmountPaid(),
                bill.getRemaining(),
                bill.getStatus(),
                bill.isOverdue(),
                bill.getCancelledAt()
        );
    }
}
