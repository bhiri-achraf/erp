-- how much of the invoice is paid: a counter, like delivered_qty on an order line
ALTER TABLE customer_invoice ADD COLUMN amount_paid numeric(15,3) NOT NULL DEFAULT 0;
ALTER TABLE customer_invoice ADD CONSTRAINT chk_invoice_paid
    CHECK (amount_paid >= 0 AND amount_paid <= total);

-- money that came in. Never edited: a mistake is cancelled, and the row stays
CREATE TABLE customer_payment (
    id            bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    number        varchar(30)   NOT NULL UNIQUE,
    customer_id   bigint        NOT NULL REFERENCES partner (id) ON DELETE RESTRICT,
    payment_date  date          NOT NULL,
    method        varchar(20)   NOT NULL CHECK (method IN ('CASH', 'BANK_TRANSFER', 'CHEQUE', 'CARD')),
    reference     varchar(100),
    amount        numeric(15,3) NOT NULL CHECK (amount > 0),
    notes         text,
    cancelled_at  timestamptz,
    created_by    bigint        NOT NULL REFERENCES users (id) ON DELETE RESTRICT,
    created_at    timestamptz   NOT NULL DEFAULT now()
);

CREATE INDEX idx_payment_customer ON customer_payment (customer_id);

-- which invoices it pays, and how much of each
CREATE TABLE customer_payment_line (
    id                   bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_payment_id  bigint        NOT NULL REFERENCES customer_payment (id) ON DELETE RESTRICT,
    customer_invoice_id  bigint        NOT NULL REFERENCES customer_invoice (id) ON DELETE RESTRICT,
    amount               numeric(15,3) NOT NULL CHECK (amount > 0),
    created_at           timestamptz   NOT NULL DEFAULT now(),

    CONSTRAINT uq_payment_line UNIQUE (customer_payment_id, customer_invoice_id)
);

CREATE INDEX idx_payment_line_invoice ON customer_payment_line (customer_invoice_id);

INSERT INTO number_sequence (code, prefix, current_year)
VALUES ('CUSTOMER_PAYMENT', 'PAY', extract(YEAR FROM now())::int);
