package com.erp.erp.purchase.dto;

import com.erp.erp.common.money.PaymentMethod;
import com.erp.erp.purchase.entity.SupplierPayment;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record SupplierPaymentResponse(
        Long id,
        String number,
        Long supplierId,
        String supplierName,
        LocalDate paymentDate,
        PaymentMethod method,
        String reference,
        BigDecimal amount,
        String notes,
        Instant cancelledAt,
        String createdBy,
        Instant createdAt,
        List<SupplierPaymentLineResponse> lines
) {
    public static SupplierPaymentResponse from(SupplierPayment payment) {
        return new SupplierPaymentResponse(
                payment.getId(),
                payment.getNumber(),
                payment.getSupplier().getId(),
                payment.getSupplier().getName(),
                payment.getPaymentDate(),
                payment.getMethod(),
                payment.getReference(),
                payment.getAmount(),
                payment.getNotes(),
                payment.getCancelledAt(),
                payment.getCreatedBy().getFullName(),
                payment.getCreatedAt(),
                payment.getLines().stream().map(SupplierPaymentLineResponse::from).toList()
        );
    }
}
