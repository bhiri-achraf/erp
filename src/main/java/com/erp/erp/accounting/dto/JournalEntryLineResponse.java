package com.erp.erp.accounting.dto;

import com.erp.erp.accounting.entity.JournalEntryLine;

import java.math.BigDecimal;

public record JournalEntryLineResponse(
        Long id,
        Long accountId,
        String accountCode,
        String accountName,
        BigDecimal debit,
        BigDecimal credit
) {
    public static JournalEntryLineResponse from(JournalEntryLine line) {
        return new JournalEntryLineResponse(
                line.getId(),
                line.getAccount().getId(),
                line.getAccount().getCode(),
                line.getAccount().getName(),
                line.getDebit(),
                line.getCredit()
        );
    }
}
