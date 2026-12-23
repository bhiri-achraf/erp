-- how much of the bill is paid: a counter, like on customer_invoice
ALTER TABLE supplier_bill ADD COLUMN amount_paid numeric(15,3) NOT NULL DEFAULT 0;
ALTER TABLE supplier_bill ADD CONSTRAINT chk_bill_paid
    CHECK (amount_paid >= 0 AND amount_paid <= total);
-- money can never be on a cancelled bill
ALTER TABLE supplier_bill ADD CONSTRAINT chk_bill_cancelled_unpaid
    CHECK (cancelled_at IS NULL OR amount_paid = 0);

-- money that went out. Never edited: a mistake is cancelled, and the row stays
CREATE TABLE supplier_payment (
    id            bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    number        varchar(30)   NOT NULL UNIQUE,
    supplier_id   bigint        NOT NULL REFERENCES partner (id) ON DELETE RESTRICT,
    payment_date  date          NOT NULL,
    method        varchar(20)   NOT NULL CHECK (method IN ('CASH', 'BANK_TRANSFER', 'CHEQUE', 'CARD')),
    reference     varchar(100),
    amount        numeric(15,3) NOT NULL CHECK (amount > 0),
    notes         text,
    cancelled_at  timestamptz,
    created_by    bigint        NOT NULL REFERENCES users (id) ON DELETE RESTRICT,
    created_at    timestamptz   NOT NULL DEFAULT now()
);

CREATE INDEX idx_supplier_payment_supplier ON supplier_payment (supplier_id);

-- which bills it pays, and how much of each
CREATE TABLE supplier_payment_line (
    id                   bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    supplier_payment_id  bigint        NOT NULL REFERENCES supplier_payment (id) ON DELETE RESTRICT,
    supplier_bill_id     bigint        NOT NULL REFERENCES supplier_bill (id) ON DELETE RESTRICT,
    amount               numeric(15,3) NOT NULL CHECK (amount > 0),
    created_at           timestamptz   NOT NULL DEFAULT now(),

    CONSTRAINT uq_supplier_payment_line UNIQUE (supplier_payment_id, supplier_bill_id)
);

CREATE INDEX idx_supplier_payment_line_bill ON supplier_payment_line (supplier_bill_id);

INSERT INTO number_sequence (code, prefix, current_year)
VALUES ('SUPPLIER_PAYMENT', 'SPAY', extract(YEAR FROM now())::int);
