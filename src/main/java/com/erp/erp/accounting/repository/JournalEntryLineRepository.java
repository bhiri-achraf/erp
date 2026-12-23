package com.erp.erp.accounting.repository;

import com.erp.erp.accounting.dto.AccountBalance;
import com.erp.erp.accounting.entity.JournalEntryLine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface JournalEntryLineRepository extends JpaRepository<JournalEntryLine, Long> {

    // the database adds everything: one row per account comes back, not thousands of lines
    @Query("""
            select new com.erp.erp.accounting.dto.AccountBalance(
                a.id, a.code, a.name, a.type, sum(l.debit), sum(l.credit))
            from JournalEntryLine l
            join l.account a
            join l.journalEntry e
            where e.entryDate <= :date
            group by a.id, a.code, a.name, a.type
            order by a.code
            """)
    List<AccountBalance> findBalances(LocalDate date);

    boolean existsByAccountId(Long accountId);
}
