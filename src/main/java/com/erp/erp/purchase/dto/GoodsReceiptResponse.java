package com.erp.erp.purchase.dto;

import com.erp.erp.purchase.entity.GoodsReceipt;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record GoodsReceiptResponse(
        Long id,
        String number,
        Long purchaseOrderId,
        String orderNumber,
        String supplierName,
        String warehouseName,
        LocalDate receiptDate,
        String notes,
        String createdBy,
        Instant createdAt,
        List<GoodsReceiptLineResponse> lines
) {
    public static GoodsReceiptResponse from(GoodsReceipt receipt) {
        return new GoodsReceiptResponse(
                receipt.getId(),
                receipt.getNumber(),
                receipt.getPurchaseOrder().getId(),
                receipt.getPurchaseOrder().getNumber(),
                receipt.getPurchaseOrder().getSupplier().getName(),
                receipt.getPurchaseOrder().getWarehouse().getName(),
                receipt.getReceiptDate(),
                receipt.getNotes(),
                receipt.getCreatedBy().getFullName(),
                receipt.getCreatedAt(),
                receipt.getLines().stream().map(GoodsReceiptLineResponse::from).toList()
        );
    }
}
