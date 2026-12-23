-- how much we gave back. Left to pay = total - paid - credited + refunded: below 0, we owe the customer
ALTER TABLE customer_invoice ADD COLUMN amount_refunded numeric(15,3) NOT NULL DEFAULT 0;
ALTER TABLE customer_invoice DROP CONSTRAINT chk_invoice_paid;
ALTER TABLE customer_invoice ADD CONSTRAINT chk_invoice_paid
    CHECK (amount_paid     BETWEEN 0 AND total
       AND amount_credited BETWEEN 0 AND total
       AND amount_refunded BETWEEN 0 AND amount_credited);

-- money that went back to the customer. Never edited: a mistake is cancelled, and the row stays
CREATE TABLE customer_refund (
    id                   bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    number               varchar(30)   NOT NULL UNIQUE,
    customer_invoice_id  bigint        NOT NULL REFERENCES customer_invoice (id) ON DELETE RESTRICT,
    refund_date          date          NOT NULL,
    method               varchar(20)   NOT NULL CHECK (method IN ('CASH', 'BANK_TRANSFER', 'CHEQUE', 'CARD')),
    reference            varchar(100),
    amount               numeric(15,3) NOT NULL CHECK (amount > 0),
    notes                text,
    cancelled_at         timestamptz,
    created_by           bigint        NOT NULL REFERENCES users (id) ON DELETE RESTRICT,
    created_at           timestamptz   NOT NULL DEFAULT now()
);

CREATE INDEX idx_refund_invoice ON customer_refund (customer_invoice_id);

-- the journal accepts one more kind of document
ALTER TABLE journal_entry DROP CONSTRAINT journal_entry_source_type_check;
ALTER TABLE journal_entry ADD CONSTRAINT journal_entry_source_type_check
    CHECK (source_type IN ('CUSTOMER_INVOICE', 'CUSTOMER_PAYMENT', 'CREDIT_NOTE', 'CUSTOMER_REFUND',
                           'SUPPLIER_BILL', 'SUPPLIER_PAYMENT'));

INSERT INTO number_sequence (code, prefix, current_year)
VALUES ('CUSTOMER_REFUND', 'RF', extract(YEAR FROM now())::int);
