package com.erp.erp.sales.dto;

import com.erp.erp.sales.entity.SalesOrderLine;

import java.math.BigDecimal;

public record SalesOrderLineResponse(
        Long id,
        int lineNo,
        Long productId,
        String sku,
        String description,
        BigDecimal quantity,
        BigDecimal deliveredQty,
        BigDecimal invoicedQty,
        BigDecimal toInvoiceQty,
        BigDecimal unitPrice,
        BigDecimal discountRate,
        BigDecimal taxRate,
        BigDecimal lineSubtotal,
        BigDecimal lineTax,
        BigDecimal lineTotal
) {
    public static SalesOrderLineResponse from(SalesOrderLine line) {
        return new SalesOrderLineResponse(
                line.getId(),
                line.getLineNo(),
                line.getProduct().getId(),
                line.getProduct().getSku(),
                line.getDescription(),
                line.getQuantity(),
                line.getDeliveredQty(),
                line.getInvoicedQty(),
                line.getToInvoiceQty(),
                line.getUnitPrice(),
                line.getDiscountRate(),
                line.getTaxRate(),
                line.getLineSubtotal(),
                line.getLineTax(),
                line.getLineTotal()
        );
    }
}