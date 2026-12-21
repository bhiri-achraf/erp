package com.erp.erp.employee.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeRequest(
        @NotBlank @Size(max = 20) String employeeNumber,
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @Email @Size(max = 255) String email,
        @Size(max = 30) String phone,
        @NotBlank @Size(max = 150) String jobTitle,
        @NotNull Long departmentId,
        Long managerId,
        @NotNull LocalDate hireDate,
        @NotNull @PositiveOrZero @Digits(integer = 12,fraction = 3) BigDecimal baseSalary
        ) {
}
