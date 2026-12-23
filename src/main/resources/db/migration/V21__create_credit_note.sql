-- how much of the invoice is taken back: a counter, like amount_paid
ALTER TABLE customer_invoice ADD COLUMN amount_credited numeric(15,3) NOT NULL DEFAULT 0;
ALTER TABLE customer_invoice DROP CONSTRAINT chk_invoice_paid;
ALTER TABLE customer_invoice ADD CONSTRAINT chk_invoice_paid
    CHECK (amount_paid >= 0 AND amount_credited >= 0 AND amount_paid + amount_credited <= total);

ALTER TABLE customer_invoice_line ADD COLUMN credited_qty numeric(15,3) NOT NULL DEFAULT 0;
ALTER TABLE customer_invoice_line ADD CONSTRAINT chk_invoice_line_credited
    CHECK (credited_qty >= 0 AND credited_qty <= quantity);

-- takes back all or a part of one invoice. Never edited: the customer already has it
CREATE TABLE credit_note (
    id                   bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    number               varchar(30)   NOT NULL UNIQUE,
    customer_invoice_id  bigint        NOT NULL REFERENCES customer_invoice (id) ON DELETE RESTRICT,
    issue_date           date          NOT NULL,
    reason               varchar(255)  NOT NULL,
    subtotal             numeric(15,3) NOT NULL CHECK (subtotal >= 0),
    tax_total            numeric(15,3) NOT NULL CHECK (tax_total >= 0),
    total                numeric(15,3) NOT NULL CHECK (total > 0),
    created_by           bigint        NOT NULL REFERENCES users (id) ON DELETE RESTRICT,
    created_at           timestamptz   NOT NULL DEFAULT now(),

    CONSTRAINT chk_credit_note_total CHECK (total = subtotal + tax_total)
);

CREATE INDEX idx_credit_note_invoice ON credit_note (customer_invoice_id);

CREATE TABLE credit_note_line (
    id                        bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    credit_note_id            bigint        NOT NULL REFERENCES credit_note (id) ON DELETE RESTRICT,
    customer_invoice_line_id  bigint        NOT NULL REFERENCES customer_invoice_line (id) ON DELETE RESTRICT,
    quantity                  numeric(15,3) NOT NULL CHECK (quantity > 0),
    line_subtotal             numeric(15,3) NOT NULL CHECK (line_subtotal >= 0),
    line_tax                  numeric(15,3) NOT NULL CHECK (line_tax >= 0),
    line_total                numeric(15,3) NOT NULL CHECK (line_total >= 0),
    created_at                timestamptz   NOT NULL DEFAULT now(),

    CONSTRAINT uq_credit_note_line        UNIQUE (credit_note_id, customer_invoice_line_id),
    CONSTRAINT chk_credit_note_line_total CHECK (line_total = line_subtotal + line_tax)
);

CREATE INDEX idx_credit_note_line_invoice_line ON credit_note_line (customer_invoice_line_id);

-- the journal accepts one more kind of document
ALTER TABLE journal_entry DROP CONSTRAINT journal_entry_source_type_check;
ALTER TABLE journal_entry ADD CONSTRAINT journal_entry_source_type_check
    CHECK (source_type IN ('CUSTOMER_INVOICE', 'CUSTOMER_PAYMENT', 'CREDIT_NOTE', 'SUPPLIER_BILL', 'SUPPLIER_PAYMENT'));

INSERT INTO number_sequence (code, prefix, current_year)
VALUES ('CREDIT_NOTE', 'CN', extract(YEAR FROM now())::int);
