package com.erp.erp.sales.dto;

import com.erp.erp.sales.entity.CustomerInvoice;
import com.erp.erp.common.money.InvoiceStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record CustomerInvoiceResponse(
        Long id,
        String number,
        Long salesOrderId,
        String orderNumber,
        Long customerId,
        String customerName,
        String customerTaxId,
        String customerAddress,
        LocalDate issueDate,
        LocalDate dueDate,
        BigDecimal subtotal,
        BigDecimal taxTotal,
        BigDecimal total,
        BigDecimal amountPaid,
        BigDecimal amountCredited,
        BigDecimal amountRefunded,
        BigDecimal remaining,
        InvoiceStatus status,
        boolean overdue,
        String notes,
        String createdBy,
        Instant createdAt,
        List<CustomerInvoiceLineResponse> lines
) {
    public static CustomerInvoiceResponse from(CustomerInvoice invoice) {
        return new CustomerInvoiceResponse(
                invoice.getId(),
                invoice.getNumber(),
                invoice.getSalesOrder().getId(),
                invoice.getSalesOrder().getNumber(),
                invoice.getSalesOrder().getCustomer().getId(),
                invoice.getCustomerName(),
                invoice.getCustomerTaxId(),
                invoice.getCustomerAddress(),
                invoice.getIssueDate(),
                invoice.getDueDate(),
                invoice.getSubtotal(),
                invoice.getTaxTotal(),
                invoice.getTotal(),
                invoice.getAmountPaid(),
                invoice.getAmountCredited(),
                invoice.getAmountRefunded(),
                invoice.getRemaining(),
                invoice.getStatus(),
                invoice.isOverdue(),
                invoice.getNotes(),
                invoice.getCreatedBy().getFullName(),
                invoice.getCreatedAt(),
                invoice.getLines().stream().map(CustomerInvoiceLineResponse::from).toList()
        );
    }
}
