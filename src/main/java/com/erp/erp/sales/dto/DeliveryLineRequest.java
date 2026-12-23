package com.erp.erp.sales.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record DeliveryLineRequest(
        @NotNull Long orderLineId,
        @NotNull @Positive @Digits(integer = 12, fraction = 3) BigDecimal quantity
) {
}
