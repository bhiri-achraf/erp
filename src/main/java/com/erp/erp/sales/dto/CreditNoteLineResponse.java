package com.erp.erp.sales.dto;

import com.erp.erp.sales.entity.CreditNoteLine;
import com.erp.erp.sales.entity.CustomerInvoiceLine;

import java.math.BigDecimal;

public record CreditNoteLineResponse(
        Long id,
        String sku,
        String description,
        BigDecimal quantity,
        BigDecimal unitPrice,
        BigDecimal discountRate,
        BigDecimal taxRate,
        BigDecimal lineSubtotal,
        BigDecimal lineTax,
        BigDecimal lineTotal
) {
    public static CreditNoteLineResponse from(CreditNoteLine line) {
        CustomerInvoiceLine invoiceLine = line.getCustomerInvoiceLine();
        return new CreditNoteLineResponse(
                line.getId(),
                invoiceLine.getSalesOrderLine().getProduct().getSku(),
                invoiceLine.getDescription(),
                line.getQuantity(),
                invoiceLine.getUnitPrice(),
                invoiceLine.getDiscountRate(),
                invoiceLine.getTaxRate(),
                line.getLineSubtotal(),
                line.getLineTax(),
                line.getLineTotal()
        );
    }
}
