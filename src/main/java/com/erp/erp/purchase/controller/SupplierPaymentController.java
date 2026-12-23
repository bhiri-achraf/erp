package com.erp.erp.purchase.controller;

import com.erp.erp.auth.CurrentUserId;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.purchase.dto.*;
import com.erp.erp.purchase.service.SupplierPaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/supplier-payments")
@RequiredArgsConstructor
public class SupplierPaymentController {
    private final SupplierPaymentService supplierPaymentService;

    @GetMapping
    public PageResponse<SupplierPaymentSummary> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort
    ) {
        return supplierPaymentService.findAll(page, size, sort);
    }

    @GetMapping("/{id}")
    public SupplierPaymentResponse findOne(@PathVariable Long id) {
        return supplierPaymentService.findOne(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public SupplierPaymentResponse create(@Valid @RequestBody SupplierPaymentRequest request,
                                       @CurrentUserId Long userId) {
        return supplierPaymentService.create(request, userId);
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public SupplierPaymentResponse cancel(@PathVariable Long id, @CurrentUserId Long userId) {
        return supplierPaymentService.cancel(id, userId);
    }
}
