package com.erp.erp.accounting.service;

import com.erp.erp.accounting.dto.AccountRequest;
import com.erp.erp.accounting.dto.AccountResponse;
import com.erp.erp.accounting.entity.Account;
import com.erp.erp.accounting.repository.AccountRepository;
import com.erp.erp.common.exception.ConflictException;
import com.erp.erp.common.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountService {
    private final AccountRepository accountRepository;

    // by code, as text: 411, 4456, 4457, 512. Accountants read it in this order
    public List<AccountResponse> findAll() {
        return accountRepository.findAll(Sort.by("code")).stream()
                .map(AccountResponse::from)
                .toList();
    }

    @Transactional
    public AccountResponse create(AccountRequest request) {
        if (accountRepository.existsByCode(request.code())) {
            throw new ConflictException("Account " + request.code() + " already exists");
        }
        Account account = new Account(request.code(), request.name().trim(), request.type(), request.active());
        return AccountResponse.from(accountRepository.save(account));
    }

    @Transactional
    public AccountResponse update(Long id, AccountRequest request) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Account not found"));
        if (accountRepository.existsByCodeAndIdNot(request.code(), id)) {
            throw new ConflictException("Account " + request.code() + " already exists");
        }
        account.update(request.code(), request.name().trim(), request.type(), request.active());
        return AccountResponse.from(account);
    }
}
