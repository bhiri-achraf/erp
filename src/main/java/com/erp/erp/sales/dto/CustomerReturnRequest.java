package com.erp.erp.sales.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

public record CustomerReturnRequest(
        @NotNull Long deliveryId,
        @NotNull @PastOrPresent LocalDate returnDate,
        @NotBlank @Size(max = 255) String reason,
        @NotEmpty @Size(max = 100) List<@NotNull @Valid CustomerReturnLineRequest> lines
) {
    @AssertTrue(message = "The same delivery line is there twice")
    public boolean isEachLineOnce() {
        return lines == null || lines.stream().filter(l -> l != null).map(CustomerReturnLineRequest::deliveryLineId)
                .distinct().count() == lines.stream().filter(l -> l != null).count();
    }
}
