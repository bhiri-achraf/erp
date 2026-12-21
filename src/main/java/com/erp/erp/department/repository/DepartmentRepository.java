package com.erp.erp.department.repository;

import com.erp.erp.department.entity.Department;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
    Boolean existsByCode(String code);
    boolean existsByCodeAndIdNot(String code, Long id);
    @Override
    @EntityGraph(attributePaths = "parent")
    Page<Department> findAll(Pageable pageable);
}
