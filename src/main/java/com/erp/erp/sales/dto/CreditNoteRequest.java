package com.erp.erp.sales.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

// no prices: the backend takes them from the invoice
public record CreditNoteRequest(
        @NotNull Long invoiceId,
        @NotBlank @Size(max = 255) String reason,
        @NotEmpty @Size(max = 100) List<@NotNull @Valid CreditNoteLineRequest> lines
) {
    @AssertTrue(message = "The same line is there twice")
    public boolean isEachLineOnce() {
        return lines == null || lines.stream().filter(l -> l != null).map(CreditNoteLineRequest::invoiceLineId)
                .distinct().count() == lines.stream().filter(l -> l != null).count();
    }
}
