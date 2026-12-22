package com.erp.erp.product.dto;

import com.erp.erp.product.entity.ProductCategory;

import java.time.Instant;

public record ProductCategoryResponse(
        Long id,
        Long parentId,
        String name,
        Instant createdAt,
        Instant updatedAt
) {
    public static ProductCategoryResponse from(ProductCategory productCategory) {
        return new ProductCategoryResponse(
                productCategory.getId(),
                productCategory.getParent() == null ? null : productCategory.getParent().getId(),
                productCategory.getName(),
                productCategory.getCreatedAt(),
                productCategory.getUpdatedAt()
        );
    }
}
