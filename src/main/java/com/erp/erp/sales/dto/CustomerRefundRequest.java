package com.erp.erp.sales.dto;

import com.erp.erp.common.money.PaymentMethod;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CustomerRefundRequest(
        @NotNull Long invoiceId,
        @NotNull @PastOrPresent LocalDate refundDate,
        @NotNull PaymentMethod method,
        @Size(max = 100) String reference,
        @NotNull @Positive @Digits(integer = 12, fraction = 3) BigDecimal amount,
        @Size(max = 2000) String notes
) {
}
