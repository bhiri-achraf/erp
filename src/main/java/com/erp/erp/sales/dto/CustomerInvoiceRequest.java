package com.erp.erp.sales.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// no lines and no prices: the backend takes them from the order
public record CustomerInvoiceRequest(
        @NotNull Long salesOrderId,
        @Size(max = 2000) String notes
) {
}
