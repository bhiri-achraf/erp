package com.erp.erp.accounting.service;

import com.erp.erp.accounting.dto.JournalEntryLineRequest;
import com.erp.erp.accounting.dto.JournalEntryRequest;
import com.erp.erp.accounting.dto.JournalEntryResponse;
import com.erp.erp.accounting.dto.JournalEntrySummary;
import com.erp.erp.accounting.entity.Account;
import com.erp.erp.accounting.entity.JournalEntry;
import com.erp.erp.accounting.repository.AccountRepository;
import com.erp.erp.accounting.repository.JournalEntryRepository;
import com.erp.erp.common.exception.ConflictException;
import com.erp.erp.common.exception.NotFoundException;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.common.web.Paging;
import com.erp.erp.sequence.service.NumberSequenceService;
import com.erp.erp.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JournalEntryService {
    private static final Map<String, String> SORTABLE = Map.of(
            "number", "number",
            "entryDate", "entryDate",
            "description", "description",
            "total", "total"
    );

    private final JournalEntryRepository journalEntryRepository;
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final NumberSequenceService numberSequenceService;

    public PageResponse<JournalEntrySummary> findAll(int page, int size, String sort) {
        Pageable pageable = Paging.of(page, size, sort, SORTABLE, Sort.by("id").descending());
        return PageResponse.from(journalEntryRepository.findAll(pageable).map(JournalEntrySummary::from));
    }

    public JournalEntryResponse findOne(Long id) {
        JournalEntry entry = findWithLines(id);
        return JournalEntryResponse.from(entry, journalEntryRepository.findByReversalOfId(id).orElse(null));
    }

    @Transactional
    public JournalEntryResponse create(JournalEntryRequest request, Long userId) {
        Map<Long, Account> accounts = findAccounts(request.lines());
        JournalEntry entry = new JournalEntry(numberSequenceService.next("JOURNAL_ENTRY"), request.entryDate(),
                request.description().trim(), userRepository.getReferenceById(userId));
        for (JournalEntryLineRequest line : request.lines()) {
            Account account = accounts.get(line.accountId());
            if (line.debit() != null) {
                entry.debit(account, line.debit());
            } else {
                entry.credit(account, line.credit());
            }
        }
        return JournalEntryResponse.from(save(entry), null);
    }

    @Transactional
    public JournalEntryResponse reverse(Long id, Long userId) {
        JournalEntry entry = findWithLines(id);
        // the invoice would still be there, but not in the book any more
        if (entry.getSourceType() != null) {
            throw new ConflictException(entry.getNumber() + " was written by the app for "
                    + entry.getDescription() + ": it follows its document");
        }
        return JournalEntryResponse.from(takeBack(id, userId), null);
    }

    // also used when a document is cancelled
    @Transactional
    public JournalEntry takeBack(Long id, Long userId) {
        // lock first: two people can't reverse the same entry at the same moment
        journalEntryRepository.findLockedById(id)
                .orElseThrow(() -> new NotFoundException("Journal entry not found"));
        JournalEntry entry = findWithLines(id);
        journalEntryRepository.findByReversalOfId(id).ifPresent(reversal -> {
            throw new ConflictException(entry.getNumber() + " is already reversed by " + reversal.getNumber());
        });
        JournalEntry reversal = entry.reverse(numberSequenceService.next("JOURNAL_ENTRY"), LocalDate.now(),
                userRepository.getReferenceById(userId));
        return save(reversal);
    }

    // the only place that saves an entry: nothing goes in the book without this check
    @Transactional
    public JournalEntry save(JournalEntry entry) {
        entry.checkBalanced();
        return journalEntryRepository.save(entry);
    }

    private JournalEntry findWithLines(Long id) {
        return journalEntryRepository.findWithLinesById(id)
                .orElseThrow(() -> new NotFoundException("Journal entry not found"));
    }

    // all the accounts in one query, not one query per line
    private Map<Long, Account> findAccounts(List<JournalEntryLineRequest> lines) {
        List<Long> ids = lines.stream().map(JournalEntryLineRequest::accountId).distinct().toList();
        Map<Long, Account> accounts = accountRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Account::getId, Function.identity()));
        for (Long id : ids) {
            Account account = accounts.get(id);
            if (account == null) {
                throw new NotFoundException("Account not found");
            }
            if (!account.isActive()) {
                throw new ConflictException("Account " + account.getCode() + " is turned off");
            }
        }
        return accounts;
    }
}
