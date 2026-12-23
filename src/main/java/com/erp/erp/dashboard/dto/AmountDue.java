package com.erp.erp.dashboard.dto;

import java.math.BigDecimal;

// 3 late invoices, 1250.000 in total
public record AmountDue(long count, BigDecimal amount) {
}
