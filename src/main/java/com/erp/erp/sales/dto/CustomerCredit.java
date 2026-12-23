package com.erp.erp.sales.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;

// unpaid = invoices, notInvoiced = confirmed orders that are not on an invoice yet
public record CustomerCredit(BigDecimal creditLimit, BigDecimal unpaid, BigDecimal notInvoiced) {

    public CustomerCredit {
        notInvoiced = notInvoiced.setScale(3, RoundingMode.HALF_UP);
    }

    public BigDecimal getUsed() {
        return unpaid.add(notInvoiced);
    }

    // null = no limit. Below 0 = the customer is already over it
    public BigDecimal getAvailable() {
        return creditLimit == null ? null : creditLimit.subtract(getUsed());
    }
}
