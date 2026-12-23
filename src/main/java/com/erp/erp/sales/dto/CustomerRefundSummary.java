package com.erp.erp.sales.dto;

import com.erp.erp.common.money.PaymentMethod;
import com.erp.erp.sales.entity.CustomerRefund;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

// one row of the list
public record CustomerRefundSummary(
        Long id,
        String number,
        Long invoiceId,
        String invoiceNumber,
        String customerName,
        LocalDate refundDate,
        PaymentMethod method,
        String reference,
        BigDecimal amount,
        Instant cancelledAt
) {
    public static CustomerRefundSummary from(CustomerRefund refund) {
        return new CustomerRefundSummary(
                refund.getId(),
                refund.getNumber(),
                refund.getCustomerInvoice().getId(),
                refund.getCustomerInvoice().getNumber(),
                refund.getCustomerInvoice().getCustomerName(),
                refund.getRefundDate(),
                refund.getMethod(),
                refund.getReference(),
                refund.getAmount(),
                refund.getCancelledAt()
        );
    }
}
