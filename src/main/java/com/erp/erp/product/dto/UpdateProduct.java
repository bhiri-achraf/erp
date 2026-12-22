package com.erp.erp.product.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record UpdateProduct(
        @NotNull @Valid CreateProduct product,
        @NotNull Boolean active,
        @NotNull Integer lockVersion
) {
}
