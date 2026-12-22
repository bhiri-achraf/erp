package com.erp.erp.product.dto;

import com.erp.erp.product.entity.ProductType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateProduct(
        @NotBlank @Size(max = 50) String sku,
        @NotBlank @Size(max = 255) String name,
        String description,
        @NotNull ProductType type,
        Long categoryId,
        @NotNull Long uomId,
        @NotNull Long taxRateId,
        @NotNull @PositiveOrZero @Digits(integer = 12, fraction = 3) BigDecimal salePrice,
        @NotNull @PositiveOrZero @Digits(integer = 12, fraction = 3) BigDecimal purchasePrice,
        @NotNull @PositiveOrZero @Digits(integer = 12, fraction = 3) BigDecimal reorderLevel
) {
}
