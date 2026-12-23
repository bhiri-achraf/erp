package com.erp.erp.sales.dto;

import com.erp.erp.sales.entity.CustomerPayment;
import com.erp.erp.common.money.PaymentMethod;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record CustomerPaymentResponse(
        Long id,
        String number,
        Long customerId,
        String customerName,
        LocalDate paymentDate,
        PaymentMethod method,
        String reference,
        BigDecimal amount,
        String notes,
        Instant cancelledAt,
        String createdBy,
        Instant createdAt,
        List<CustomerPaymentLineResponse> lines
) {
    public static CustomerPaymentResponse from(CustomerPayment payment) {
        return new CustomerPaymentResponse(
                payment.getId(),
                payment.getNumber(),
                payment.getCustomer().getId(),
                payment.getCustomer().getName(),
                payment.getPaymentDate(),
                payment.getMethod(),
                payment.getReference(),
                payment.getAmount(),
                payment.getNotes(),
                payment.getCancelledAt(),
                payment.getCreatedBy().getFullName(),
                payment.getCreatedAt(),
                payment.getLines().stream().map(CustomerPaymentLineResponse::from).toList()
        );
    }
}
