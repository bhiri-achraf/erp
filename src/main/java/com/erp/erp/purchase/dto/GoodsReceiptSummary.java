package com.erp.erp.purchase.dto;

import com.erp.erp.purchase.entity.GoodsReceipt;

import java.time.LocalDate;

public record GoodsReceiptSummary(
        Long id,
        String number,
        Long purchaseOrderId,
        String orderNumber,
        String supplierName,
        String warehouseName,
        LocalDate receiptDate,
        String createdBy
) {
    public static GoodsReceiptSummary from(GoodsReceipt receipt) {
        return new GoodsReceiptSummary(
                receipt.getId(),
                receipt.getNumber(),
                receipt.getPurchaseOrder().getId(),
                receipt.getPurchaseOrder().getNumber(),
                receipt.getPurchaseOrder().getSupplier().getName(),
                receipt.getPurchaseOrder().getWarehouse().getName(),
                receipt.getReceiptDate(),
                receipt.getCreatedBy().getFullName()
        );
    }
}
