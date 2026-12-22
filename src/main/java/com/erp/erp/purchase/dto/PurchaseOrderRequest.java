package com.erp.erp.purchase.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record PurchaseOrderRequest(
        @NotNull Long supplierId,
        @NotNull Long warehouseId,
        @NotNull LocalDate orderDate,
        LocalDate expectedDate,
        @Size(max = 2000) String notes,
        @NotEmpty @Size(max = 100) List<@NotNull @Valid PurchaseOrderLineRequest> lines
) {
    @AssertTrue(message = "The expected date can't be before the order date")
    public boolean isExpectedDateValid() {
        return expectedDate == null || orderDate == null || !expectedDate.isBefore(orderDate);
    }
}
