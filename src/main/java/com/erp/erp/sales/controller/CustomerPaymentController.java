package com.erp.erp.sales.controller;

import com.erp.erp.auth.CurrentUserId;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.sales.dto.*;
import com.erp.erp.sales.service.CustomerPaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer-payments")
@RequiredArgsConstructor
public class CustomerPaymentController {
    private final CustomerPaymentService customerPaymentService;

    @GetMapping
    public PageResponse<CustomerPaymentSummary> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort
    ) {
        return customerPaymentService.findAll(page, size, sort);
    }

    @GetMapping("/{id}")
    public CustomerPaymentResponse findOne(@PathVariable Long id) {
        return customerPaymentService.findOne(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public CustomerPaymentResponse create(@Valid @RequestBody CustomerPaymentRequest request,
                                       @CurrentUserId Long userId) {
        return customerPaymentService.create(request, userId);
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public CustomerPaymentResponse cancel(@PathVariable Long id, @CurrentUserId Long userId) {
        return customerPaymentService.cancel(id, userId);
    }
}
