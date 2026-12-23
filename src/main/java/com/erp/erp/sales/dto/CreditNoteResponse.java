package com.erp.erp.sales.dto;

import com.erp.erp.sales.entity.CreditNote;
import com.erp.erp.sales.entity.CustomerInvoice;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record CreditNoteResponse(
        Long id,
        String number,
        Long invoiceId,
        String invoiceNumber,
        String customerName,
        String customerTaxId,
        String customerAddress,
        LocalDate issueDate,
        String reason,
        BigDecimal subtotal,
        BigDecimal taxTotal,
        BigDecimal total,
        String createdBy,
        Instant createdAt,
        List<CreditNoteLineResponse> lines
) {
    public static CreditNoteResponse from(CreditNote note) {
        CustomerInvoice invoice = note.getCustomerInvoice();
        return new CreditNoteResponse(
                note.getId(),
                note.getNumber(),
                invoice.getId(),
                invoice.getNumber(),
                invoice.getCustomerName(),
                invoice.getCustomerTaxId(),
                invoice.getCustomerAddress(),
                note.getIssueDate(),
                note.getReason(),
                note.getSubtotal(),
                note.getTaxTotal(),
                note.getTotal(),
                note.getCreatedBy().getFullName(),
                note.getCreatedAt(),
                note.getLines().stream().map(CreditNoteLineResponse::from).toList()
        );
    }
}
