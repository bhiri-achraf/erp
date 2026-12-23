package com.erp.erp.sales.dto;

import com.erp.erp.sales.entity.CustomerInvoice;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record CustomerInvoiceResponse(
        Long id,
        String number,
        Long salesOrderId,
        String orderNumber,
        String customerName,
        String customerTaxId,
        String customerAddress,
        LocalDate issueDate,
        LocalDate dueDate,
        BigDecimal subtotal,
        BigDecimal taxTotal,
        BigDecimal total,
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
                invoice.getCustomerName(),
                invoice.getCustomerTaxId(),
                invoice.getCustomerAddress(),
                invoice.getIssueDate(),
                invoice.getDueDate(),
                invoice.getSubtotal(),
                invoice.getTaxTotal(),
                invoice.getTotal(),
                invoice.getNotes(),
                invoice.getCreatedBy().getFullName(),
                invoice.getCreatedAt(),
                invoice.getLines().stream().map(CustomerInvoiceLineResponse::from).toList()
        );
    }
}
