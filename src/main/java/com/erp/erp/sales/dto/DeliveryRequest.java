package com.erp.erp.sales.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

public record DeliveryRequest(
        @NotNull Long salesOrderId,
        @NotNull @PastOrPresent LocalDate deliveryDate,
        @Size(max = 2000) String notes,
        @NotEmpty @Size(max = 100) List<@NotNull @Valid DeliveryLineRequest> lines
) {
    @AssertTrue(message = "The same order line is there twice")
    public boolean isEachLineOnce() {
        return lines == null || lines.stream().filter(l -> l != null).map(DeliveryLineRequest::orderLineId)
                .distinct().count() == lines.stream().filter(l -> l != null).count();
    }
}
