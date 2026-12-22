package com.erp.erp.units.repository;

import com.erp.erp.units.entity.UnitOfMeasure;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UnitRepository extends JpaRepository<UnitOfMeasure,Long> {

}
