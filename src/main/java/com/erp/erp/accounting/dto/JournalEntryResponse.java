package com.erp.erp.accounting.dto;

import com.erp.erp.accounting.entity.JournalEntry;
import com.erp.erp.accounting.entity.JournalSource;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record JournalEntryResponse(
        Long id,
        String number,
        LocalDate entryDate,
        String description,
        BigDecimal total,
        JournalSource sourceType,
        Long sourceId,
        Long reversalOfId,
        String reversalOfNumber,
        Long reversedById,
        String reversedByNumber,
        String createdBy,
        Instant createdAt,
        List<JournalEntryLineResponse> lines
) {
    // reversedBy = the entry that takes this one back, or null
    public static JournalEntryResponse from(JournalEntry entry, JournalEntry reversedBy) {
        JournalEntry reversalOf = entry.getReversalOf();
        return new JournalEntryResponse(
                entry.getId(),
                entry.getNumber(),
                entry.getEntryDate(),
                entry.getDescription(),
                entry.getTotal(),
                entry.getSourceType(),
                entry.getSourceId(),
                reversalOf == null ? null : reversalOf.getId(),
                reversalOf == null ? null : reversalOf.getNumber(),
                reversedBy == null ? null : reversedBy.getId(),
                reversedBy == null ? null : reversedBy.getNumber(),
                entry.getCreatedBy().getFullName(),
                entry.getCreatedAt(),
                entry.getLines().stream().map(JournalEntryLineResponse::from).toList()
        );
    }
}
