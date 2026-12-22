package com.erp.erp.product.repository;

import com.erp.erp.product.entity.ProductCategory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductCategoryRepository extends JpaRepository<ProductCategory, Long> {
    boolean existsByNameIgnoreCaseAndParentId(String name, Long parentId);
}