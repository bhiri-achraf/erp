package com.erp.erp.accounting.controller;

import com.erp.erp.accounting.dto.JournalEntryRequest;
import com.erp.erp.accounting.dto.JournalEntryResponse;
import com.erp.erp.accounting.dto.JournalEntrySummary;
import com.erp.erp.accounting.service.JournalEntryService;
import com.erp.erp.auth.CurrentUserId;
import com.erp.erp.common.web.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/journal-entries")
@RequiredArgsConstructor
public class JournalEntryController {
    private final JournalEntryService journalEntryService;

    @GetMapping
    public PageResponse<JournalEntrySummary> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort
    ) {
        return journalEntryService.findAll(page, size, sort);
    }

    @GetMapping("/{id}")
    public JournalEntryResponse findOne(@PathVariable Long id) {
        return journalEntryService.findOne(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public JournalEntryResponse create(@Valid @RequestBody JournalEntryRequest request, @CurrentUserId Long userId) {
        return journalEntryService.create(request, userId);
    }

    @PostMapping("/{id}/reverse")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public JournalEntryResponse reverse(@PathVariable Long id, @CurrentUserId Long userId) {
        return journalEntryService.reverse(id, userId);
    }
}
