package com.erp.erp.sales.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreditNoteLineRequest(
        @NotNull Long invoiceLineId,
        @NotNull @Positive @Digits(integer = 12, fraction = 3) BigDecimal quantity
) {
}
