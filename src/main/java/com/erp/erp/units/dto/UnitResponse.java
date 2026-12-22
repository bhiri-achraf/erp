package com.erp.erp.units.dto;

import com.erp.erp.units.entity.UnitOfMeasure;

import java.math.BigDecimal;
import java.time.Instant;

public record UnitResponse(
        Long id,
        String code,
        String name,
        boolean allowsDecimal
) {
    public static UnitResponse from(UnitOfMeasure unit){
        return new UnitResponse(
                unit.getId(),
                unit.getCode(),
                unit.getName(),
                unit.isAllowsDecimal()
        );
    }
}
