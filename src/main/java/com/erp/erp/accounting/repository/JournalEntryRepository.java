package com.erp.erp.accounting.repository;

import com.erp.erp.accounting.entity.JournalEntry;
import com.erp.erp.accounting.entity.JournalSource;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface JournalEntryRepository extends JpaRepository<JournalEntry, Long> {

    @EntityGraph(attributePaths = {"createdBy", "reversalOf", "lines.account"})
    Optional<JournalEntry> findWithLinesById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<JournalEntry> findLockedById(Long id);

    // the entry that takes this one back
    Optional<JournalEntry> findByReversalOfId(Long id);

    // the entry of a document
    Optional<JournalEntry> findBySourceTypeAndSourceId(JournalSource sourceType, Long sourceId);
}
