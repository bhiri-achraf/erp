-- what a supplier asks us to pay. Never edited: a mistake is cancelled, and the row stays
CREATE TABLE supplier_bill (
    id                  bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    number              varchar(30)   NOT NULL UNIQUE,
    purchase_order_id   bigint        NOT NULL REFERENCES purchase_order (id) ON DELETE RESTRICT,
    -- already in the order, but the unique rule below can only use columns of this table
    supplier_id         bigint        NOT NULL REFERENCES partner (id) ON DELETE RESTRICT,
    supplier_reference  varchar(50)   NOT NULL,
    bill_date           date          NOT NULL,
    due_date            date          NOT NULL,
    subtotal            numeric(15,3) NOT NULL CHECK (subtotal >= 0),
    tax_total           numeric(15,3) NOT NULL CHECK (tax_total >= 0),
    total               numeric(15,3) NOT NULL CHECK (total >= 0),
    notes               text,
    cancelled_at        timestamptz,
    created_by          bigint        NOT NULL REFERENCES users (id) ON DELETE RESTRICT,
    created_at          timestamptz   NOT NULL DEFAULT now(),

    CONSTRAINT chk_bill_total    CHECK (total = subtotal + tax_total),
    CONSTRAINT chk_bill_due_date CHECK (due_date >= bill_date)
);

CREATE INDEX idx_bill_po       ON supplier_bill (purchase_order_id);
CREATE INDEX idx_bill_due_date ON supplier_bill (due_date);

-- the same paper can't be entered twice (and so paid twice). A cancelled one doesn't count
CREATE UNIQUE INDEX uq_bill_reference ON supplier_bill (supplier_id, supplier_reference)
    WHERE cancelled_at IS NULL;

CREATE TABLE supplier_bill_line (
    id                      bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    supplier_bill_id        bigint        NOT NULL REFERENCES supplier_bill (id) ON DELETE RESTRICT,
    purchase_order_line_id  bigint        NOT NULL REFERENCES purchase_order_line (id) ON DELETE RESTRICT,
    description             varchar(255)  NOT NULL,
    quantity                numeric(15,3) NOT NULL CHECK (quantity > 0),
    unit_price              numeric(15,3) NOT NULL CHECK (unit_price >= 0),
    tax_rate                numeric(5,2)  NOT NULL CHECK (tax_rate >= 0),
    line_subtotal           numeric(15,3) NOT NULL CHECK (line_subtotal >= 0),
    line_tax                numeric(15,3) NOT NULL CHECK (line_tax >= 0),
    line_total              numeric(15,3) NOT NULL CHECK (line_total >= 0),
    created_at              timestamptz   NOT NULL DEFAULT now(),

    CONSTRAINT uq_bill_line        UNIQUE (supplier_bill_id, purchase_order_line_id),
    CONSTRAINT chk_bill_line_total CHECK (line_total = line_subtotal + line_tax)
);

CREATE INDEX idx_bill_line_po_line ON supplier_bill_line (purchase_order_line_id);

-- stronger than V10: we only accept a bill for goods that arrived
ALTER TABLE purchase_order_line DROP CONSTRAINT chk_po_line_invoiced;
ALTER TABLE purchase_order_line ADD CONSTRAINT chk_po_line_invoiced
    CHECK (invoiced_qty >= 0 AND invoiced_qty <= received_qty);

INSERT INTO number_sequence (code, prefix, current_year)
VALUES ('SUPPLIER_BILL', 'BILL', extract(YEAR FROM now())::int);
