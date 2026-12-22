package com.erp.erp.purchase.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

public record GoodsReceiptRequest(
        @NotNull Long purchaseOrderId,
        @NotNull @PastOrPresent LocalDate receiptDate,
        @Size(max = 2000) String notes,
        @NotEmpty @Size(max = 100) List<@NotNull @Valid GoodsReceiptLineRequest> lines
) {
    @AssertTrue(message = "The same order line is there twice")
    public boolean isEachLineOnce() {
        return lines == null || lines.stream().filter(l -> l != null).map(GoodsReceiptLineRequest::orderLineId)
                .distinct().count() == lines.stream().filter(l -> l != null).count();
    }
}
