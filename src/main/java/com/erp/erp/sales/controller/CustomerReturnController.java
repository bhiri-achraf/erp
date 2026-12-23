package com.erp.erp.sales.controller;

import com.erp.erp.auth.CurrentUserId;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.sales.dto.*;
import com.erp.erp.sales.service.CustomerReturnService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer-returns")
@RequiredArgsConstructor
public class CustomerReturnController {
    private final CustomerReturnService customerReturnService;

    @GetMapping
    public PageResponse<CustomerReturnSummary> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort
    ) {
        return customerReturnService.findAll(page, size, sort);
    }

    @GetMapping("/{id}")
    public CustomerReturnResponse findOne(@PathVariable Long id) {
        return customerReturnService.findOne(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public CustomerReturnResponse create(@Valid @RequestBody CustomerReturnRequest request,
                                       @CurrentUserId Long userId) {
        return customerReturnService.create(request, userId);
    }
}
