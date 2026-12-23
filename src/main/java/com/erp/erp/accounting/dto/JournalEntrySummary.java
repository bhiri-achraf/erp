package com.erp.erp.accounting.dto;

import com.erp.erp.accounting.entity.JournalEntry;

import java.math.BigDecimal;
import java.time.LocalDate;

// one row of the list
public record JournalEntrySummary(
        Long id,
        String number,
        LocalDate entryDate,
        String description,
        BigDecimal total
) {
    public static JournalEntrySummary from(JournalEntry entry) {
        return new JournalEntrySummary(
                entry.getId(),
                entry.getNumber(),
                entry.getEntryDate(),
                entry.getDescription(),
                entry.getTotal()
        );
    }
}
