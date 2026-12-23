package com.erp.erp.purchase.controller;

import com.erp.erp.auth.CurrentUserId;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.purchase.dto.SupplierBillRequest;
import com.erp.erp.purchase.dto.SupplierBillResponse;
import com.erp.erp.purchase.dto.SupplierBillSummary;
import com.erp.erp.purchase.service.SupplierBillService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supplier-bills")
@RequiredArgsConstructor
public class SupplierBillController {
    private final SupplierBillService supplierBillService;

    @GetMapping
    public PageResponse<SupplierBillSummary> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort
    ) {
        return supplierBillService.findAll(page, size, sort);
    }

    // for the payment form: everything we still have to pay to this supplier
    @GetMapping("/open")
    public List<SupplierBillSummary> findOpen(@RequestParam Long supplierId) {
        return supplierBillService.findOpen(supplierId);
    }

    @GetMapping("/{id}")
    public SupplierBillResponse findOne(@PathVariable Long id) {
        return supplierBillService.findOne(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public SupplierBillResponse create(@Valid @RequestBody SupplierBillRequest request,
                                       @CurrentUserId Long userId) {
        return supplierBillService.create(request, userId);
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public SupplierBillResponse cancel(@PathVariable Long id, @CurrentUserId Long userId) {
        return supplierBillService.cancel(id, userId);
    }
}
