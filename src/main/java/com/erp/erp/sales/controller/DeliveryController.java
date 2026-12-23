package com.erp.erp.sales.controller;

import com.erp.erp.auth.CurrentUserId;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.sales.dto.*;
import com.erp.erp.sales.service.DeliveryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/deliveries")
@RequiredArgsConstructor
public class DeliveryController {
    private final DeliveryService deliveryService;

    @GetMapping
    public PageResponse<DeliverySummary> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort
    ) {
        return deliveryService.findAll(page, size, sort);
    }

    @GetMapping("/{id}")
    public DeliveryResponse findOne(@PathVariable Long id) {
        return deliveryService.findOne(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public DeliveryResponse create(@Valid @RequestBody DeliveryRequest request,
                                       @CurrentUserId Long userId) {
        return deliveryService.create(request, userId);
    }
}
