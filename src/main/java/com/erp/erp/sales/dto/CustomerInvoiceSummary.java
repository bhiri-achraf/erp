package com.erp.erp.sales.dto;

import com.erp.erp.sales.entity.CustomerInvoice;
import java.math.BigDecimal;
import java.time.LocalDate;

// one row of the list
public record CustomerInvoiceSummary(
        Long id,
        String number,
        Long salesOrderId,
        String orderNumber,
        String customerName,
        LocalDate issueDate,
        LocalDate dueDate,
        BigDecimal total
) {
    public static CustomerInvoiceSummary from(CustomerInvoice invoice) {
        return new CustomerInvoiceSummary(
                invoice.getId(),
                invoice.getNumber(),
                invoice.getSalesOrder().getId(),
                invoice.getSalesOrder().getNumber(),
                invoice.getCustomerName(),
                invoice.getIssueDate(),
                invoice.getDueDate(),
                invoice.getTotal()
        );
    }
}
