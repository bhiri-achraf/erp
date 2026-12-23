package com.erp.erp.accounting.dto;

import com.erp.erp.accounting.entity.AccountType;

import java.math.BigDecimal;

// one row of the trial balance
public record AccountBalance(
        Long accountId,
        String code,
        String name,
        AccountType type,
        BigDecimal debit,
        BigDecimal credit,
        BigDecimal balance
) {
    // the query calls this one: the balance is computed here
    public AccountBalance(Long accountId, String code, String name, AccountType type,
                          BigDecimal debit, BigDecimal credit) {
        this(accountId, code, name, type, debit, credit, debit.subtract(credit));
    }
}
