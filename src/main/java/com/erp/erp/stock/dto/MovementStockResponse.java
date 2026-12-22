package com.erp.erp.stock.dto;

import com.erp.erp.stock.entity.StockMovement;
import com.erp.erp.stock.entity.StockType;

import java.math.BigDecimal;
import java.time.Instant;

public record MovementStockResponse(
        Long id,
        Long productId,
        String productName,
        Long warehouseId,
        String warehouseName,
        StockType type,
        BigDecimal quantity,
        BigDecimal unitCost,
        String note,
        Instant createdAt,
        String createdBy
) {
    public static MovementStockResponse from(StockMovement stockMovement) {
        return new MovementStockResponse(
                stockMovement.getId(),
                stockMovement.getProduct().getId(),
                stockMovement.getProduct().getName(),
                stockMovement.getWarehouse().getId(),
                stockMovement.getWarehouse().getName(),
                stockMovement.getType(),
                stockMovement.getQuantity(),
                stockMovement.getUnitCost(),
                stockMovement.getNote(),
                stockMovement.getCreatedAt(),
                stockMovement.getCreatedBy().getFullName()
        );
    }
}
