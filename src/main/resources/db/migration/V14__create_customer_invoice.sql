-- what we ask the customer to pay. Never edited: the customer already has it
CREATE TABLE customer_invoice (
    id                bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    number            varchar(30)   NOT NULL UNIQUE,
    sales_order_id    bigint        NOT NULL REFERENCES sales_order (id) ON DELETE RESTRICT,
    -- copied: the customer can move later, this paper can't change
    customer_name     varchar(255)  NOT NULL,
    customer_tax_id   varchar(50),
    customer_address  varchar(500),
    issue_date        date          NOT NULL,
    due_date          date          NOT NULL,
    subtotal          numeric(15,3) NOT NULL CHECK (subtotal >= 0),
    tax_total         numeric(15,3) NOT NULL CHECK (tax_total >= 0),
    total             numeric(15,3) NOT NULL CHECK (total >= 0),
    notes             text,
    created_by        bigint        NOT NULL REFERENCES users (id) ON DELETE RESTRICT,
    created_at        timestamptz   NOT NULL DEFAULT now(),

    CONSTRAINT chk_invoice_total    CHECK (total = subtotal + tax_total),
    CONSTRAINT chk_invoice_due_date CHECK (due_date >= issue_date)
);

CREATE INDEX idx_invoice_so       ON customer_invoice (sales_order_id);
CREATE INDEX idx_invoice_due_date ON customer_invoice (due_date);

CREATE TABLE customer_invoice_line (
    id                   bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_invoice_id  bigint        NOT NULL REFERENCES customer_invoice (id) ON DELETE RESTRICT,
    sales_order_line_id  bigint        NOT NULL REFERENCES sales_order_line (id) ON DELETE RESTRICT,
    description          varchar(255)  NOT NULL,
    quantity             numeric(15,3) NOT NULL CHECK (quantity > 0),
    unit_price           numeric(15,3) NOT NULL CHECK (unit_price >= 0),
    discount_rate        numeric(5,2)  NOT NULL CHECK (discount_rate BETWEEN 0 AND 100),
    tax_rate             numeric(5,2)  NOT NULL CHECK (tax_rate >= 0),
    line_subtotal        numeric(15,3) NOT NULL CHECK (line_subtotal >= 0),
    line_tax             numeric(15,3) NOT NULL CHECK (line_tax >= 0),
    line_total           numeric(15,3) NOT NULL CHECK (line_total >= 0),
    created_at           timestamptz   NOT NULL DEFAULT now(),

    CONSTRAINT uq_invoice_line        UNIQUE (customer_invoice_id, sales_order_line_id),
    CONSTRAINT chk_invoice_line_total CHECK (line_total = line_subtotal + line_tax)
);

CREATE INDEX idx_invoice_line_so_line ON customer_invoice_line (sales_order_line_id);

-- stronger than V12: you only invoice what was delivered
ALTER TABLE sales_order_line DROP CONSTRAINT chk_so_line_invoiced;
ALTER TABLE sales_order_line ADD CONSTRAINT chk_so_line_invoiced
    CHECK (invoiced_qty >= 0 AND invoiced_qty <= delivered_qty);

INSERT INTO number_sequence (code, prefix, current_year)
VALUES ('CUSTOMER_INVOICE', 'INV', extract(YEAR FROM now())::int);
