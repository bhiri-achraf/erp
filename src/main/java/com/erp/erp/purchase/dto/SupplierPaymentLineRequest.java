package com.erp.erp.purchase.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record SupplierPaymentLineRequest(
        @NotNull Long billId,
        @NotNull @Positive @Digits(integer = 12, fraction = 3) BigDecimal amount
) {
}
