package com.erp.erp.taxrate.repository;

import com.erp.erp.taxrate.entity.TaxRate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaxRateRepository extends JpaRepository<TaxRate,Long> {
    boolean existsByCode(String code);
}
