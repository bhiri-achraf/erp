-- one event in the accounting book. Never edited, never deleted: a mistake is reversed
CREATE TABLE journal_entry (
    id              bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    number          varchar(30)   NOT NULL UNIQUE,
    entry_date      date          NOT NULL,
    description     varchar(255)  NOT NULL,
    -- the sum of the debits, which is also the sum of the credits
    total           numeric(15,3) NOT NULL CHECK (total > 0),
    -- UNIQUE: an entry can be reversed only once
    reversal_of_id  bigint UNIQUE REFERENCES journal_entry (id) ON DELETE RESTRICT,
    created_by      bigint        NOT NULL REFERENCES users (id) ON DELETE RESTRICT,
    created_at      timestamptz   NOT NULL DEFAULT now()
);

CREATE INDEX idx_journal_entry_date ON journal_entry (entry_date);

CREATE TABLE journal_entry_line (
    id                bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    journal_entry_id  bigint        NOT NULL REFERENCES journal_entry (id) ON DELETE RESTRICT,
    account_id        bigint        NOT NULL REFERENCES account (id) ON DELETE RESTRICT,
    debit             numeric(15,3) NOT NULL DEFAULT 0,
    credit            numeric(15,3) NOT NULL DEFAULT 0,
    created_at        timestamptz   NOT NULL DEFAULT now(),

    -- one side only
    CONSTRAINT chk_journal_line_side CHECK ((debit > 0 AND credit = 0) OR (credit > 0 AND debit = 0))
);

CREATE INDEX idx_journal_line_entry   ON journal_entry_line (journal_entry_id);
CREATE INDEX idx_journal_line_account ON journal_entry_line (account_id);

INSERT INTO number_sequence (code, prefix, current_year)
VALUES ('JOURNAL_ENTRY', 'JE', extract(YEAR FROM now())::int);
