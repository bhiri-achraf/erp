package com.erp.erp.sales.controller;

import com.erp.erp.auth.CurrentUserId;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.sales.dto.CreditNoteRequest;
import com.erp.erp.sales.dto.CreditNoteResponse;
import com.erp.erp.sales.dto.CreditNoteSummary;
import com.erp.erp.sales.service.CreditNoteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/credit-notes")
@RequiredArgsConstructor
public class CreditNoteController {
    private final CreditNoteService creditNoteService;

    @GetMapping
    public PageResponse<CreditNoteSummary> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort
    ) {
        return creditNoteService.findAll(page, size, sort);
    }

    @GetMapping("/{id}")
    public CreditNoteResponse findOne(@PathVariable Long id) {
        return creditNoteService.findOne(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public CreditNoteResponse create(@Valid @RequestBody CreditNoteRequest request, @CurrentUserId Long userId) {
        return creditNoteService.create(request, userId);
    }
}
