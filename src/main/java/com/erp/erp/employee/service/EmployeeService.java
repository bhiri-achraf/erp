package com.erp.erp.employee.service;

import com.erp.erp.common.exception.ConflictException;
import com.erp.erp.common.exception.NotFoundException;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.common.web.Paging;
import com.erp.erp.department.repository.DepartmentRepository;
import com.erp.erp.employee.dto.EmployeeRequest;
import com.erp.erp.employee.dto.EmployeeResponse;
import com.erp.erp.employee.entity.Employee;
import com.erp.erp.employee.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Map;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class EmployeeService {
    private static final Map<String, String> SORTABLE = Map.of(
            "employeeNumber", "employeeNumber",
            "lastName", "lastName",
            "hireDate", "hireDate"
    );
    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    public PageResponse<EmployeeResponse> findAll(int page, int size, String sort) {
        Pageable pageable = Paging.of(page, size, sort, SORTABLE, Sort.by("lastName"));
        return PageResponse.from(employeeRepository.findAll(pageable).map(EmployeeResponse::from));
    }

    @Transactional
    public EmployeeResponse create(EmployeeRequest request) {
        String number = cleanNumber(request.employeeNumber());
        String email = cleanEmail(request.email());

        if (employeeRepository.existsByEmployeeNumber(number)) {
            throw new ConflictException("Employee number already exists");
        }
        if (email != null && employeeRepository.existsByEmail(email)) {
            throw new ConflictException("Email already exists");
        }

        Employee employee = new Employee();
        apply(employee, request);
        return EmployeeResponse.from(employeeRepository.save(employee));
    }

    // copies the request into the employee: create uses it now, update will use it too
    private void apply(Employee employee, EmployeeRequest request) {
        employee.setEmployeeNumber(cleanNumber(request.employeeNumber()));
        employee.setFirstName(request.firstName().trim());
        employee.setLastName(request.lastName().trim());
        employee.setEmail(cleanEmail(request.email()));
        employee.setPhone(request.phone());
        employee.setJobTitle(request.jobTitle().trim());
        employee.setHireDate(request.hireDate());
        employee.setBaseSalary(request.baseSalary());
        employee.setDepartment(departmentRepository.findById(request.departmentId())
                .orElseThrow(() -> new NotFoundException("Department not found")));
        employee.setManager(request.managerId() == null ? null
                : employeeRepository.findById(request.managerId())
                .orElseThrow(() -> new NotFoundException("Manager not found")));
    }

    private String cleanNumber(String number) {
        return number.trim().toUpperCase(Locale.ROOT);
    }

    private String cleanEmail(String email) {
        return email == null || email.isBlank() ? null : email.trim().toLowerCase(Locale.ROOT);
    }



}
