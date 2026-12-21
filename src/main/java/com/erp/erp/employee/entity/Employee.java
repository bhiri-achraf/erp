package com.erp.erp.employee.entity;


import com.erp.erp.common.entity.BaseUpdatedEntity;
import com.erp.erp.department.entity.Department;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "employee")
@Getter
@Setter
@NoArgsConstructor
public class Employee extends BaseUpdatedEntity {

    @Column(nullable = false)
    private String employeeNumber;

    @Column(nullable = false)
    private String firstName;
    @Column(nullable = false)
    private String lastName;

    @Column( unique = true)
    private String email;

    private String phone;

    @Column(nullable = false)
    private String jobTitle;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "department_id")
    private Department department;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    private Employee manager;

    @Column(nullable = false)
    private LocalDate hireDate;

    private LocalDate terminationDate;

    @Column(nullable = false)
    private BigDecimal baseSalary = BigDecimal.ZERO;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EmployeeStatus status   = EmployeeStatus.ACTIVE;



}
