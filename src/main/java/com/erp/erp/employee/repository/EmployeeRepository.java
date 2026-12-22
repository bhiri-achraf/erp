package com.erp.erp.employee.repository;

import com.erp.erp.employee.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee,Long> {

    boolean existsByEmployeeNumber(String employeeNumber);
    boolean existsByEmail(String email);
    @Override
    @EntityGraph(attributePaths = {"department", "manager"})
    Page<Employee> findAll(Pageable pageable);
    boolean existsByEmployeeNumberAndIdNot(String employeeNumber, Long id);
    boolean existsByEmailAndIdNot(String email, Long id);

}
