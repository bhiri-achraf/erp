package com.erp.erp.accounting.dto;

import com.erp.erp.accounting.entity.Account;
import com.erp.erp.accounting.entity.AccountType;

import java.time.Instant;

public record AccountResponse(
        Long id,
        String code,
        String name,
        AccountType type,
        boolean system,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
    public static AccountResponse from(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getCode(),
                account.getName(),
                account.getType(),
                account.isSystem(),
                account.isActive(),
                account.getCreatedAt(),
                account.getUpdatedAt()
        );
    }
}
