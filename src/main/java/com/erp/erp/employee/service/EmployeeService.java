package com.erp.erp.employee.service;

import com.erp.erp.common.exception.ConflictException;
import com.erp.erp.common.exception.NotFoundException;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.common.web.Paging;
import com.erp.erp.department.repository.DepartmentRepository;
import com.erp.erp.employee.dto.EmployeeRequest;
import com.erp.erp.employee.dto.EmployeeResponse;
import com.erp.erp.employee.dto.TerminateRequest;
import com.erp.erp.employee.entity.Employee;
import com.erp.erp.employee.entity.EmployeeStatus;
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

    @Transactional
    public  EmployeeResponse update(Long id, EmployeeRequest request) {
        Employee employee = getOrThrow(id);
        String number = cleanNumber(request.employeeNumber());
        String email = cleanEmail(request.email());
        checkNotTerminated(employee);
        if(employeeRepository.existsByEmployeeNumberAndIdNot(number, id)) {
            throw new ConflictException("Employee number already exists");
        }
        if(email != null && employeeRepository.existsByEmailAndIdNot(email,id)) {
            throw new ConflictException("Email already exists");
        }
        checkManager(employee,request.managerId());
        apply(employee, request);
        return EmployeeResponse.from(employee);
    }
    @Transactional
    public EmployeeResponse terminate(Long id, TerminateRequest request) {
        Employee employee = getOrThrow(id);
        checkNotTerminated(employee);
        if (request.terminationDate().isBefore(employee.getHireDate())) {
            throw new ConflictException("The end date cannot be before the hire date");
        }
        employee.setTerminationDate(request.terminationDate());
        employee.setStatus(EmployeeStatus.TERMINATED);
        return EmployeeResponse.from(employee);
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

    private Employee getOrThrow(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Employee not found"));
    }

    private void checkNotTerminated(Employee employee) {
        if(employee.getStatus() == EmployeeStatus.TERMINATED){
            throw new ConflictException("Employee is already terminated");
        }
    }

    private void checkManager(Employee employee, Long managerId) {
        Employee current = managerId == null ? null : employeeRepository.findById(managerId).orElse(null);
        while (current != null) {
            if (current.getId().equals(employee.getId())) {
                throw new ConflictException("An employee cannot be managed by themselves or by their own team");
            }
            current = current.getManager();
        }
    }



}
