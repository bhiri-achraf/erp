package com.erp.erp.sales.dto;

import com.erp.erp.sales.entity.CreditNote;

import java.math.BigDecimal;
import java.time.LocalDate;

// one row of the list
public record CreditNoteSummary(
        Long id,
        String number,
        Long invoiceId,
        String invoiceNumber,
        String customerName,
        LocalDate issueDate,
        String reason,
        BigDecimal total
) {
    public static CreditNoteSummary from(CreditNote note) {
        return new CreditNoteSummary(
                note.getId(),
                note.getNumber(),
                note.getCustomerInvoice().getId(),
                note.getCustomerInvoice().getNumber(),
                note.getCustomerInvoice().getCustomerName(),
                note.getIssueDate(),
                note.getReason(),
                note.getTotal()
        );
    }
}
