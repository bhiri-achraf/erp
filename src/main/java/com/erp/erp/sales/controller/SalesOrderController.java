package com.erp.erp.sales.controller;

import com.erp.erp.auth.CurrentUserId;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.sales.dto.SalesOrderDocuments;
import com.erp.erp.sales.dto.SalesOrderRequest;
import com.erp.erp.sales.dto.SalesOrderResponse;
import com.erp.erp.sales.dto.SalesOrderSummary;
import com.erp.erp.sales.dto.UpdateSalesOrder;
import com.erp.erp.sales.service.SalesOrderService;
import com.erp.erp.sales.entity.SalesStatus;
import com.erp.erp.sales.service.LinkedDocumentsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sales-orders")
@RequiredArgsConstructor
public class SalesOrderController {
    private final SalesOrderService salesOrderService;
    private final LinkedDocumentsService linkedDocumentsService;

    @GetMapping
    public PageResponse<SalesOrderSummary> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) SalesStatus status
    ) {
        return salesOrderService.findAll(page, size, sort, search, status);
    }

    @GetMapping("/{id}")
    public SalesOrderResponse findOne(@PathVariable Long id) {
        return salesOrderService.findOne(id);
    }

    @GetMapping("/{id}/documents")
    public SalesOrderDocuments findDocuments(@PathVariable Long id) {
        return linkedDocumentsService.ofOrder(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public SalesOrderResponse create(@Valid @RequestBody SalesOrderRequest request,
                                        @CurrentUserId Long userId) {
        return salesOrderService.create(request, userId);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public SalesOrderResponse update(@PathVariable Long id,
                                        @Valid @RequestBody UpdateSalesOrder request) {
        return salesOrderService.update(id, request);
    }

    @PostMapping("/{id}/confirm")
    @PreAuthorize("hasRole('ADMIN')")
    public SalesOrderResponse confirm(@PathVariable Long id) {
        return salesOrderService.confirm(id);
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public SalesOrderResponse cancel(@PathVariable Long id) {
        return salesOrderService.cancel(id);
    }
}