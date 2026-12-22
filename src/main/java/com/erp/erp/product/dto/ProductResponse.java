package com.erp.erp.product.dto;

import com.erp.erp.product.entity.Product;
import com.erp.erp.product.entity.ProductType;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
        Long id,
        String sku,
        String name,
        String description,
        ProductType type,
        Long categoryId,
        String categoryName,
        Long uomId,
        String uomCode,
        Long taxRateId,
        BigDecimal taxRate,
        BigDecimal salePrice,
        BigDecimal purchasePrice,
        BigDecimal averageCost,
        BigDecimal reorderLevel,
        boolean active,
        int lockVersion,
        Instant createdAt,
        Instant updatedAt
) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getDescription(),
                product.getType(),
                product.getCategory() == null ? null : product.getCategory().getId(),
                product.getCategory() == null ? null : product.getCategory().getName(),
                product.getUom().getId(),
                product.getUom().getCode(),
                product.getTaxRate().getId(),
                product.getTaxRate().getRate(),
                product.getSalePrice(),
                product.getPurchasePrice(),
                product.getAverageCost(),
                product.getReorderLevel(),
                product.isActive(),
                product.getLockVersion(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
