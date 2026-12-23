package com.erp.erp.accounting.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record TrialBalanceResponse(
        LocalDate date,
        BigDecimal totalDebit,
        BigDecimal totalCredit,
        List<AccountBalance> accounts
) {
    public static TrialBalanceResponse of(LocalDate date, List<AccountBalance> accounts) {
        return new TrialBalanceResponse(
                date,
                accounts.stream().map(AccountBalance::debit).reduce(BigDecimal.ZERO, BigDecimal::add),
                accounts.stream().map(AccountBalance::credit).reduce(BigDecimal.ZERO, BigDecimal::add),
                accounts
        );
    }
}
