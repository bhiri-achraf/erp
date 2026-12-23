package com.erp.erp.accounting.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record JournalEntryLineRequest(
        @NotNull Long accountId,
        @Positive @Digits(integer = 12, fraction = 3) BigDecimal debit,
        @Positive @Digits(integer = 12, fraction = 3) BigDecimal credit
) {
    @AssertTrue(message = "Fill the debit or the credit, not both")
    public boolean isOneSideOnly() {
        return (debit == null) != (credit == null);
    }
}
