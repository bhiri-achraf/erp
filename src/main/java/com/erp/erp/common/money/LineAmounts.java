package com.erp.erp.common.money;

import java.math.BigDecimal;
import java.math.RoundingMode;

// the money of one line: orders and invoices must count the same way
public record LineAmounts(BigDecimal subtotal, BigDecimal tax, BigDecimal total) {
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    public static LineAmounts of(BigDecimal quantity, BigDecimal unitPrice,
                                 BigDecimal discountRate, BigDecimal taxRate) {
        // 10% discount = the customer pays 90%
        BigDecimal toPay = HUNDRED.subtract(discountRate);
        BigDecimal subtotal = quantity.multiply(unitPrice).multiply(toPay)
                .divide(HUNDRED, 3, RoundingMode.HALF_UP);
        BigDecimal tax = subtotal.multiply(taxRate).divide(HUNDRED, 3, RoundingMode.HALF_UP);
        return new LineAmounts(subtotal, tax, subtotal.add(tax));
    }

    public LineAmounts minus(LineAmounts other) {
        return new LineAmounts(subtotal.subtract(other.subtotal), tax.subtract(other.tax), total.subtract(other.total));
    }
}
