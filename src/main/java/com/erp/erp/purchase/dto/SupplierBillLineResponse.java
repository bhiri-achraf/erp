package com.erp.erp.purchase.dto;

import com.erp.erp.purchase.entity.SupplierBillLine;

import java.math.BigDecimal;

public record SupplierBillLineResponse(
        Long id,
        String sku,
        String description,
        BigDecimal quantity,
        BigDecimal unitPrice,
        BigDecimal taxRate,
        BigDecimal lineSubtotal,
        BigDecimal lineTax,
        BigDecimal lineTotal
) {
    public static SupplierBillLineResponse from(SupplierBillLine line) {
        return new SupplierBillLineResponse(
                line.getId(),
                line.getPurchaseOrderLine().getProduct().getSku(),
                line.getDescription(),
                line.getQuantity(),
                line.getUnitPrice(),
                line.getTaxRate(),
                line.getLineSubtotal(),
                line.getLineTax(),
                line.getLineTotal()
        );
    }
}
