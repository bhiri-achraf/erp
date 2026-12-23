package com.erp.erp.purchase.dto;

import com.erp.erp.purchase.entity.PurchaseOrderLine;

import java.math.BigDecimal;

public record PurchaseOrderLineResponse(
        Long id,
        int lineNo,
        Long productId,
        String sku,
        String description,
        BigDecimal quantity,
        BigDecimal receivedQty,
        BigDecimal invoicedQty,
        BigDecimal unitPrice,
        BigDecimal taxRate,
        BigDecimal lineSubtotal,
        BigDecimal lineTax,
        BigDecimal lineTotal
) {
    public static PurchaseOrderLineResponse from(PurchaseOrderLine line) {
        return new PurchaseOrderLineResponse(
                line.getId(),
                line.getLineNo(),
                line.getProduct().getId(),
                line.getProduct().getSku(),
                line.getDescription(),
                line.getQuantity(),
                line.getReceivedQty(),
                line.getInvoicedQty(),
                line.getUnitPrice(),
                line.getTaxRate(),
                line.getLineSubtotal(),
                line.getLineTax(),
                line.getLineTotal()
        );
    }
}