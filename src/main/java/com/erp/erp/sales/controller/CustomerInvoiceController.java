package com.erp.erp.sales.controller;

import com.erp.erp.auth.CurrentUserId;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.sales.dto.*;
import com.erp.erp.sales.service.CustomerInvoiceService;
import com.erp.erp.sales.service.LinkedDocumentsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customer-invoices")
@RequiredArgsConstructor
public class CustomerInvoiceController {
    private final CustomerInvoiceService customerInvoiceService;
    private final LinkedDocumentsService linkedDocumentsService;

    @GetMapping
    public PageResponse<CustomerInvoiceSummary> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) InvoiceFilter filter
    ) {
        return customerInvoiceService.findAll(page, size, sort, search, filter);
    }

    // for the payment form: everything this customer still has to pay
    @GetMapping("/open")
    public List<CustomerInvoiceSummary> findOpen(@RequestParam Long customerId) {
        return customerInvoiceService.findOpen(customerId);
    }

    @GetMapping("/{id}")
    public CustomerInvoiceResponse findOne(@PathVariable Long id) {
        return customerInvoiceService.findOne(id);
    }

    @GetMapping("/{id}/documents")
    public CustomerInvoiceDocuments findDocuments(@PathVariable Long id) {
        return linkedDocumentsService.ofInvoice(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public CustomerInvoiceResponse create(@Valid @RequestBody CustomerInvoiceRequest request,
                                       @CurrentUserId Long userId) {
        return customerInvoiceService.create(request, userId);
    }
}
