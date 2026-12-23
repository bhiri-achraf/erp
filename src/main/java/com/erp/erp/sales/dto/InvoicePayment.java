package com.erp.erp.sales.dto;

import com.erp.erp.common.money.PaymentMethod;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

// amount = what this invoice received. The payment can be bigger: it can pay several invoices
public record InvoicePayment(
        Long id,
        String number,
        LocalDate paymentDate,
        PaymentMethod method,
        BigDecimal amount,
        Instant cancelledAt
) {
}
