package com.erp.erp.employee.dto;

import com.erp.erp.employee.entity.Employee;
import com.erp.erp.employee.entity.EmployeeStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeResponse(
        Long id,
        String employeeNumber,
        String firstName,
        String lastName,
        String email,
        String phone,
        String jobTitle,
        Long departmentId,
        String departmentName,
        Long managerId,
        String managerName,
        LocalDate hireDate,
        LocalDate terminationDate,
        BigDecimal baseSalary,
        EmployeeStatus status
) {
    public static EmployeeResponse from(Employee employee) {
        Employee manager = employee.getManager();
        return new EmployeeResponse(
                employee.getId(),
                employee.getEmployeeNumber(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getPhone(),
                employee.getJobTitle(),
                employee.getDepartment().getId(),
                employee.getDepartment().getName(),
                manager == null ? null : manager.getId(),
                manager == null ? null : manager.getFirstName() + " " + manager.getLastName(),
                employee.getHireDate(),
                employee.getTerminationDate(),
                employee.getBaseSalary(),
                employee.getStatus()
        );
    }
}