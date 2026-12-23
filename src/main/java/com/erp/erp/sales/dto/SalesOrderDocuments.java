package com.erp.erp.sales.dto;

import java.util.List;

// everything that was made from one sales order
public record SalesOrderDocuments(
        List<DeliverySummary> deliveries,
        List<CustomerReturnSummary> returns,
        List<CustomerInvoiceSummary> invoices
) {
}
