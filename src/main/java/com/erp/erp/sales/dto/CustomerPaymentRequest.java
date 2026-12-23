package com.erp.erp.sales.dto;

import com.erp.erp.common.money.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

// no total: it is the sum of the lines
public record CustomerPaymentRequest(
        @NotNull Long customerId,
        @NotNull @PastOrPresent LocalDate paymentDate,
        @NotNull PaymentMethod method,
        @Size(max = 100) String reference,
        @Size(max = 2000) String notes,
        @NotEmpty @Size(max = 100) List<@NotNull @Valid CustomerPaymentLineRequest> lines
) {
    @AssertTrue(message = "The same invoice is there twice")
    public boolean isEachInvoiceOnce() {
        return lines == null || lines.stream().filter(l -> l != null).map(CustomerPaymentLineRequest::invoiceId)
                .distinct().count() == lines.stream().filter(l -> l != null).count();
    }
}
