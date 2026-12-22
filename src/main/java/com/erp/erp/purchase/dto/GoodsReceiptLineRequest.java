package com.erp.erp.purchase.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record GoodsReceiptLineRequest(
        @NotNull Long orderLineId,
        @NotNull @Positive @Digits(integer = 12, fraction = 3) BigDecimal quantity
) {
}
