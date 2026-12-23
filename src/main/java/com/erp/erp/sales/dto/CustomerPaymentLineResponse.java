package com.erp.erp.sales.dto;

import com.erp.erp.sales.entity.CustomerPaymentLine;

import java.math.BigDecimal;

public record CustomerPaymentLineResponse(
        Long id,
        Long invoiceId,
        String invoiceNumber,
        BigDecimal amount
) {
    public static CustomerPaymentLineResponse from(CustomerPaymentLine line) {
        return new CustomerPaymentLineResponse(
                line.getId(),
                line.getCustomerInvoice().getId(),
                line.getCustomerInvoice().getNumber(),
                line.getAmount()
        );
    }
}
