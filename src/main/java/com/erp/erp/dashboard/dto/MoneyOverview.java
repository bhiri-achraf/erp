package com.erp.erp.dashboard.dto;

import com.erp.erp.purchase.dto.SupplierBillSummary;
import com.erp.erp.sales.dto.CustomerInvoiceSummary;

import java.math.BigDecimal;
import java.util.List;

// sales are without tax: the tax is not our money
public record MoneyOverview(
        BigDecimal salesThisMonth,
        BigDecimal salesLastMonth,
        AmountDue lateInvoices,
        List<CustomerInvoiceSummary> oldestLateInvoices,
        AmountDue billsToPay,
        List<SupplierBillSummary> nextBills
) {
}
