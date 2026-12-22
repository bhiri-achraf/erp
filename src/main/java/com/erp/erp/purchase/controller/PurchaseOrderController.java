package com.erp.erp.purchase.controller;

import com.erp.erp.auth.CurrentUserId;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.purchase.dto.PurchaseOrderRequest;
import com.erp.erp.purchase.dto.PurchaseOrderResponse;
import com.erp.erp.purchase.dto.PurchaseOrderSummary;
import com.erp.erp.purchase.dto.UpdatePurchaseOrder;
import com.erp.erp.purchase.service.PurchaseOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/purchase-orders")
@RequiredArgsConstructor
public class PurchaseOrderController {
    private final PurchaseOrderService purchaseOrderService;

    @GetMapping
    public PageResponse<PurchaseOrderSummary> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort
    ) {
        return purchaseOrderService.findAll(page, size, sort);
    }

    @GetMapping("/{id}")
    public PurchaseOrderResponse findOne(@PathVariable Long id) {
        return purchaseOrderService.findOne(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public PurchaseOrderResponse create(@Valid @RequestBody PurchaseOrderRequest request,
                                        @CurrentUserId Long userId) {
        return purchaseOrderService.create(request, userId);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public PurchaseOrderResponse update(@PathVariable Long id,
                                        @Valid @RequestBody UpdatePurchaseOrder request) {
        return purchaseOrderService.update(id, request);
    }

    @PostMapping("/{id}/confirm")
    @PreAuthorize("hasRole('ADMIN')")
    public PurchaseOrderResponse confirm(@PathVariable Long id) {
        return purchaseOrderService.confirm(id);
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public PurchaseOrderResponse cancel(@PathVariable Long id) {
        return purchaseOrderService.cancel(id);
    }
}