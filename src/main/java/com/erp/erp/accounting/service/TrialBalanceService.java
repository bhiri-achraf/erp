package com.erp.erp.accounting.service;

import com.erp.erp.accounting.dto.TrialBalanceResponse;
import com.erp.erp.accounting.repository.JournalEntryLineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TrialBalanceService {
    private final JournalEntryLineRepository journalEntryLineRepository;

    // how much was in each account at the end of this day. No date = today
    public TrialBalanceResponse find(LocalDate date) {
        LocalDate day = date == null ? LocalDate.now() : date;
        return TrialBalanceResponse.of(day, journalEntryLineRepository.findBalances(day));
    }
}
