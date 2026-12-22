package com.erp.erp.stock.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record StockAdjustmentRequest(
        @NotNull Long productId,
        @NotNull Long warehouseId,
        @NotNull @Digits(integer = 12, fraction = 3) BigDecimal quantity,
        @NotBlank @Size(max = 255) String note
) {
}
