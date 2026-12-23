package com.erp.erp.sales.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record SalesOrderLineRequest(
        @NotNull Long productId,
        @NotNull @Positive @Digits(integer = 12, fraction = 3) BigDecimal quantity,
        // empty = the product's sales price
        @PositiveOrZero @Digits(integer = 12, fraction = 3) BigDecimal unitPrice,
        // in %, empty = no discount
        @PositiveOrZero @DecimalMax("100") @Digits(integer = 3, fraction = 2) BigDecimal discountRate
) {
}
