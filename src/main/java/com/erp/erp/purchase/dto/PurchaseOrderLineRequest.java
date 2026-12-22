package com.erp.erp.purchase.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record PurchaseOrderLineRequest(
        @NotNull Long productId,
        @NotNull @Positive @Digits(integer = 12, fraction = 3) BigDecimal quantity,
        // empty = the product's purchase price
        @PositiveOrZero @Digits(integer = 12, fraction = 3) BigDecimal unitPrice
) {
}
