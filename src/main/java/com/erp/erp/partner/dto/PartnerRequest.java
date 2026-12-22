package com.erp.erp.partner.dto;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record PartnerRequest(
        @NotBlank @Size(max = 20) String code,
        @NotBlank @Size(max = 255) String name,
        @NotNull Boolean customer,
        @NotNull Boolean supplier,
        @Size(max = 50) String taxId,
        @Email @Size(max = 255) String email,
        @Size(max = 30) String phone,
        @Size(max = 255) String address,
        @Size(max = 100) String city,
        @Size(max = 100) String country,
        @NotNull @PositiveOrZero Integer paymentTermsDays,
        @PositiveOrZero @Digits(integer = 12, fraction = 3) BigDecimal creditLimit,
        String notes
) {
    @AssertTrue(message = "Choose customer, supplier, or both")
    public boolean isCustomerOrSupplier() {
        return Boolean.TRUE.equals(customer) || Boolean.TRUE.equals(supplier);
    }
}