package com.erp.erp.purchase.dto;

import com.erp.erp.common.money.PaymentMethod;
import com.erp.erp.purchase.entity.SupplierPayment;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

// one row of the list
public record SupplierPaymentSummary(
        Long id,
        String number,
        String supplierName,
        LocalDate paymentDate,
        PaymentMethod method,
        String reference,
        BigDecimal amount,
        Instant cancelledAt
) {
    public static SupplierPaymentSummary from(SupplierPayment payment) {
        return new SupplierPaymentSummary(
                payment.getId(),
                payment.getNumber(),
                payment.getSupplier().getName(),
                payment.getPaymentDate(),
                payment.getMethod(),
                payment.getReference(),
                payment.getAmount(),
                payment.getCancelledAt()
        );
    }
}
