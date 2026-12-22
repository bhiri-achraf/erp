package com.erp.erp.stock.controller;

import com.erp.erp.auth.CurrentUserId;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.stock.dto.MovementStockResponse;
import com.erp.erp.stock.dto.StockAdjustmentRequest;
import com.erp.erp.stock.dto.StockLevelResponse;
import com.erp.erp.stock.service.StockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/stocks")
public class StockController {

    private final StockService stockService;

    @GetMapping("/levels")
    public PageResponse<StockLevelResponse> findLevels(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort
    ) {
        return stockService.findLevels(page, size, sort);
    }

    @GetMapping("/movements")
    public PageResponse<MovementStockResponse> findMovements(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort
    ) {
        return stockService.findMovements(page, size, sort);
    }

    @PostMapping("/adjustments")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public StockLevelResponse adjust(@Valid @RequestBody StockAdjustmentRequest request,
                                     @CurrentUserId Long userId) {
        return stockService.adjust(request, userId);
    }
}
