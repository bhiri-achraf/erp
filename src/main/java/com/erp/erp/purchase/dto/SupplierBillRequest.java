package com.erp.erp.purchase.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// everything here is copied from the supplier's paper
public record SupplierBillRequest(
        @NotNull Long purchaseOrderId,
        @NotBlank @Size(max = 50) String supplierReference,
        @NotNull @PastOrPresent LocalDate billDate,
        LocalDate dueDate,
        @NotNull @PositiveOrZero @Digits(integer = 12, fraction = 3) BigDecimal total,
        @Size(max = 2000) String notes,
        @NotEmpty @Size(max = 100) List<@NotNull @Valid SupplierBillLineRequest> lines
) {
    @AssertTrue(message = "The due date can't be before the bill date")
    public boolean isDueDateValid() {
        return dueDate == null || billDate == null || !dueDate.isBefore(billDate);
    }

    @AssertTrue(message = "The same order line is there twice")
    public boolean isEachLineOnce() {
        return lines == null || lines.stream().filter(l -> l != null).map(SupplierBillLineRequest::orderLineId)
                .distinct().count() == lines.stream().filter(l -> l != null).count();
    }
}
