package com.erp.erp.sales.dto;

import com.erp.erp.common.money.PaymentMethod;
import com.erp.erp.sales.entity.CustomerRefund;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record CustomerRefundResponse(
        Long id,
        String number,
        Long invoiceId,
        String invoiceNumber,
        String customerName,
        LocalDate refundDate,
        PaymentMethod method,
        String reference,
        BigDecimal amount,
        String notes,
        Instant cancelledAt,
        String createdBy,
        Instant createdAt
) {
    public static CustomerRefundResponse from(CustomerRefund refund) {
        return new CustomerRefundResponse(
                refund.getId(),
                refund.getNumber(),
                refund.getCustomerInvoice().getId(),
                refund.getCustomerInvoice().getNumber(),
                refund.getCustomerInvoice().getCustomerName(),
                refund.getRefundDate(),
                refund.getMethod(),
                refund.getReference(),
                refund.getAmount(),
                refund.getNotes(),
                refund.getCancelledAt(),
                refund.getCreatedBy().getFullName(),
                refund.getCreatedAt()
        );
    }
}
