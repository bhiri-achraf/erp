package com.erp.erp.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateProductCategory(
         Long parentId,
         @NotBlank @Size(max = 150) String name

) {
}
