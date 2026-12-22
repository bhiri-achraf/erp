package com.erp.erp.stock.dto;

import com.erp.erp.stock.entity.StockLevel;

import java.math.BigDecimal;
import java.time.Instant;

public record StockLevelResponse(
        Long id,
        Long productId,
        String productName,
        Long warehouseId,
        String warehouseName,
        BigDecimal quantityOnHand,
        BigDecimal quantityReserved,
        BigDecimal available,
        Instant updatedAt
) {
    public static StockLevelResponse from( StockLevel stockLevel) {
        return new StockLevelResponse(
                stockLevel.getId(),
                stockLevel.getProduct().getId(),
                stockLevel.getProduct().getName(),
                stockLevel.getWarehouse().getId(),
                stockLevel.getWarehouse().getName(),
                stockLevel.getQuantityOnHand(),
                stockLevel.getQuantityReserved(),
                stockLevel.getAvailable(),
                stockLevel.getUpdatedAt()
        );
    }
}
