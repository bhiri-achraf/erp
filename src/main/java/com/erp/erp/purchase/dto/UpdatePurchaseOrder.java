package com.erp.erp.purchase.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record UpdatePurchaseOrder(
        @NotNull @Valid PurchaseOrderRequest order,
        @NotNull Integer lockVersion
) {
}
