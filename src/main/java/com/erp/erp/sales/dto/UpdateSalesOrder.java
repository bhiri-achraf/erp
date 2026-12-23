package com.erp.erp.sales.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record UpdateSalesOrder(
        @NotNull @Valid SalesOrderRequest order,
        @NotNull Integer lockVersion
) {
}
