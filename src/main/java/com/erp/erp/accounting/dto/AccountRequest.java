package com.erp.erp.accounting.dto;

import com.erp.erp.accounting.entity.AccountType;
import jakarta.validation.constraints.*;

public record AccountRequest(
        @NotNull @Pattern(regexp = "[1-9][0-9]{2,9}", message = "3 to 10 digits, and the first one is not 0") String code,
        @NotBlank @Size(max = 150) String name,
        @NotNull AccountType type,
        @NotNull Boolean active
) {
}
