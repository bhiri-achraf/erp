package com.erp.erp.accounting.entity;

import com.erp.erp.common.entity.BaseEntity;
import com.erp.erp.common.exception.ConflictException;
import com.erp.erp.user.entity.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "journal_entry")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class JournalEntry extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String number;

    @Column(nullable = false)
    private LocalDate entryDate;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private BigDecimal total = BigDecimal.ZERO;

    // the entry this one takes back, or null
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reversal_of_id")
    private JournalEntry reversalOf;

    // the document that wrote this entry. Both null = a person wrote it
    @Enumerated(EnumType.STRING)
    private JournalSource sourceType;

    private Long sourceId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @OneToMany(mappedBy = "journalEntry", cascade = CascadeType.PERSIST)
    @OrderBy("id")
    private List<JournalEntryLine> lines = new ArrayList<>();

    public JournalEntry(String number, LocalDate entryDate, String description, User createdBy) {
        this.number = number;
        this.entryDate = entryDate;
        this.description = description;
        this.createdBy = createdBy;
    }

    // an entry written by the app, for a document
    public JournalEntry(String number, LocalDate entryDate, String description, User createdBy,
                        JournalSource sourceType, Long sourceId) {
        this(number, entryDate, description, createdBy);
        this.sourceType = sourceType;
        this.sourceId = sourceId;
    }

    // 0 = no line: an invoice without tax has nothing to write in 4457
    public void debit(Account account, BigDecimal amount) {
        if (amount.signum() == 0) {
            return;
        }
        lines.add(new JournalEntryLine(this, account, amount, BigDecimal.ZERO));
        total = total.add(amount);
    }

    public void credit(Account account, BigDecimal amount) {
        if (amount.signum() == 0) {
            return;
        }
        lines.add(new JournalEntryLine(this, account, BigDecimal.ZERO, amount));
    }

    // the rule of all accounting. compareTo and not equals: 100 and 100.000 are the same money
    public void checkBalanced() {
        BigDecimal credits = lines.stream().map(JournalEntryLine::getCredit)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (total.compareTo(credits) != 0) {
            throw new ConflictException("Debit is " + total.toPlainString() + " and credit is "
                    + credits.toPlainString() + ": they must be equal");
        }
    }

    // the same lines with the two sides swapped: together, the two entries give 0
    public JournalEntry reverse(String number, LocalDate date, User user) {
        if (reversalOf != null) {
            throw new ConflictException(this.number + " is a reversal: write a new entry instead");
        }
        JournalEntry reversal = new JournalEntry(number, date, "Reversal of " + this.number, user);
        reversal.reversalOf = this;
        for (JournalEntryLine line : lines) {
            if (line.getDebit().signum() > 0) {
                reversal.credit(line.getAccount(), line.getDebit());
            } else {
                reversal.debit(line.getAccount(), line.getCredit());
            }
        }
        return reversal;
    }
}
