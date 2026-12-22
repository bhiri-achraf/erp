package com.erp.erp.taxrate.dto;

import com.erp.erp.taxrate.entity.TaxRate;

import java.math.BigDecimal;
import java.time.Instant;

public record TaxRateResponse(
        Long id,
        String code,
        String name,
        BigDecimal rate,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
    public static TaxRateResponse from(TaxRate taxRate) {
        return new TaxRateResponse(
                taxRate.getId(),
                taxRate.getCode(),
                taxRate.getName(),
                taxRate.getRate(),
                taxRate.isActive(),
                taxRate.getCreatedAt(),
                taxRate.getUpdatedAt()
        );
    }
}
