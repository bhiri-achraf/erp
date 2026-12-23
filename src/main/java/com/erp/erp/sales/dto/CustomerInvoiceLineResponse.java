package com.erp.erp.sales.dto;

import com.erp.erp.sales.entity.CustomerInvoiceLine;
import java.math.BigDecimal;

public record CustomerInvoiceLineResponse(
        Long id,
        String sku,
        String description,
        BigDecimal quantity,
        BigDecimal creditedQty,
        BigDecimal unitPrice,
        BigDecimal discountRate,
        BigDecimal taxRate,
        BigDecimal lineSubtotal,
        BigDecimal lineTax,
        BigDecimal lineTotal
) {
    public static CustomerInvoiceLineResponse from(CustomerInvoiceLine line) {
        return new CustomerInvoiceLineResponse(
                line.getId(),
                line.getSalesOrderLine().getProduct().getSku(),
                line.getDescription(),
                line.getQuantity(),
                line.getCreditedQty(),
                line.getUnitPrice(),
                line.getDiscountRate(),
                line.getTaxRate(),
                line.getLineSubtotal(),
                line.getLineTax(),
                line.getLineTotal()
        );
    }
}
