package com.erp.erp.product.repository;

import com.erp.erp.product.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
    boolean existsBySku(String sku);

    @Override
    @EntityGraph(attributePaths = {"category", "uom", "taxRate"})
    Page<Product> findAll(Pageable pageable);
    boolean existsBySkuAndIdNot(String sku, Long id);
}