package com.erp.erp.purchase.controller;

import com.erp.erp.auth.CurrentUserId;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.purchase.dto.*;
import com.erp.erp.purchase.service.GoodsReceiptService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/goods-receipts")
@RequiredArgsConstructor
public class GoodsReceiptController {
    private final GoodsReceiptService goodsReceiptService;

    @GetMapping
    public PageResponse<GoodsReceiptSummary> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort
    ) {
        return goodsReceiptService.findAll(page, size, sort);
    }

    @GetMapping("/{id}")
    public GoodsReceiptResponse findOne(@PathVariable Long id) {
        return goodsReceiptService.findOne(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public GoodsReceiptResponse create(@Valid @RequestBody GoodsReceiptRequest request,
                                       @CurrentUserId Long userId) {
        return goodsReceiptService.create(request, userId);
    }
}
