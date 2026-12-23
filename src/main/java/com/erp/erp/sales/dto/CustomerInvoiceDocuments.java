package com.erp.erp.sales.dto;

import java.util.List;

// everything that changed what is left to pay on one invoice
public record CustomerInvoiceDocuments(
        List<InvoicePayment> payments,
        List<CreditNoteSummary> creditNotes,
        List<CustomerRefundSummary> refunds
) {
}
