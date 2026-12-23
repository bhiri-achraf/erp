package com.erp.erp.accounting.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

public record JournalEntryRequest(
        @NotNull @PastOrPresent LocalDate entryDate,
        @NotBlank @Size(max = 255) String description,
        @NotNull @Size(min = 2, max = 100) List<@NotNull @Valid JournalEntryLineRequest> lines
) {
}
