package com.erp.erp.purchase.dto;

import com.erp.erp.purchase.entity.SupplierPaymentLine;

import java.math.BigDecimal;

public record SupplierPaymentLineResponse(
        Long id,
        Long billId,
        String billNumber,
        String supplierReference,
        BigDecimal amount
) {
    public static SupplierPaymentLineResponse from(SupplierPaymentLine line) {
        return new SupplierPaymentLineResponse(
                line.getId(),
                line.getSupplierBill().getId(),
                line.getSupplierBill().getNumber(),
                line.getSupplierBill().getSupplierReference(),
                line.getAmount()
        );
    }
}
