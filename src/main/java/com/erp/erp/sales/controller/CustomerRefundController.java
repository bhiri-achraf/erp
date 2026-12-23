package com.erp.erp.sales.controller;

import com.erp.erp.auth.CurrentUserId;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.sales.dto.CustomerRefundRequest;
import com.erp.erp.sales.dto.CustomerRefundResponse;
import com.erp.erp.sales.dto.CustomerRefundSummary;
import com.erp.erp.sales.service.CustomerRefundService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer-refunds")
@RequiredArgsConstructor
public class CustomerRefundController {
    private final CustomerRefundService customerRefundService;

    @GetMapping
    public PageResponse<CustomerRefundSummary> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort
    ) {
        return customerRefundService.findAll(page, size, sort);
    }

    @GetMapping("/{id}")
    public CustomerRefundResponse findOne(@PathVariable Long id) {
        return customerRefundService.findOne(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public CustomerRefundResponse create(@Valid @RequestBody CustomerRefundRequest request,
                                         @CurrentUserId Long userId) {
        return customerRefundService.create(request, userId);
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public CustomerRefundResponse cancel(@PathVariable Long id, @CurrentUserId Long userId) {
        return customerRefundService.cancel(id, userId);
    }
}
