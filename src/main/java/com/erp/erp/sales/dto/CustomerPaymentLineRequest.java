package com.erp.erp.sales.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CustomerPaymentLineRequest(
        @NotNull Long invoiceId,
        @NotNull @Positive @Digits(integer = 12, fraction = 3) BigDecimal amount
) {
}
