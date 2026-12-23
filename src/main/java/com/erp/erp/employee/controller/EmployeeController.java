package com.erp.erp.employee.controller;

import com.erp.erp.common.web.PageResponse;
import com.erp.erp.employee.dto.EmployeeRequest;
import com.erp.erp.employee.dto.EmployeeResponse;
import com.erp.erp.employee.dto.TerminateRequest;
import com.erp.erp.employee.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class EmployeeController {
    private final EmployeeService employeeService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'VIEWER')")
    public PageResponse<EmployeeResponse> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort
    ){
        return employeeService.findAll(page, size, sort);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse create(@Valid @RequestBody EmployeeRequest request){
        return employeeService.create(request);
    }

    @PutMapping("/{id}")
    public EmployeeResponse update(@PathVariable Long id, @Valid @RequestBody EmployeeRequest request) {
        return employeeService.update(id, request);
    }

    @PostMapping("/{id}/terminate")
    public EmployeeResponse terminate(@PathVariable Long id, @Valid @RequestBody TerminateRequest request) {
        return employeeService.terminate(id, request);
    }
}
