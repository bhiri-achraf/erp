package com.erp.erp.taxrate.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateTaxRate(
        @NotBlank @Size(max = 20) String code,
        @NotBlank @Size(max = 100) String name,
        @NotNull @PositiveOrZero @Digits(integer = 2, fraction = 2) BigDecimal rate
        ) {
}
