package com.erp.erp.purchase.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

// no price: the backend takes it from the order
public record SupplierBillLineRequest(
        @NotNull Long orderLineId,
        @NotNull @Positive @Digits(integer = 12, fraction = 3) BigDecimal quantity
) {
}
