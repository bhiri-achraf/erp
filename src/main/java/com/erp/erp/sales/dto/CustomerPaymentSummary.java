package com.erp.erp.sales.dto;

import com.erp.erp.sales.entity.CustomerPayment;
import com.erp.erp.sales.entity.PaymentMethod;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

// one row of the list
public record CustomerPaymentSummary(
        Long id,
        String number,
        String customerName,
        LocalDate paymentDate,
        PaymentMethod method,
        String reference,
        BigDecimal amount,
        Instant cancelledAt
) {
    public static CustomerPaymentSummary from(CustomerPayment payment) {
        return new CustomerPaymentSummary(
                payment.getId(),
                payment.getNumber(),
                payment.getCustomer().getName(),
                payment.getPaymentDate(),
                payment.getMethod(),
                payment.getReference(),
                payment.getAmount(),
                payment.getCancelledAt()
        );
    }
}
