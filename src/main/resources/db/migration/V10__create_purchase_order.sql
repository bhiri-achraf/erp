CREATE TABLE purchase_order (
                                id             bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                number         varchar(30)   NOT NULL UNIQUE,
                                supplier_id    bigint        NOT NULL REFERENCES partner (id) ON DELETE RESTRICT,
                                warehouse_id   bigint        NOT NULL REFERENCES warehouse (id) ON DELETE RESTRICT,
                                status         varchar(20)   NOT NULL DEFAULT 'DRAFT'
                                    CHECK (status IN ('DRAFT', 'CONFIRMED', 'PARTIALLY_RECEIVED', 'RECEIVED', 'CANCELLED')),
                                order_date     date          NOT NULL DEFAULT current_date,
                                expected_date  date,
                                subtotal       numeric(15,3) NOT NULL DEFAULT 0 CHECK (subtotal >= 0),
                                tax_total      numeric(15,3) NOT NULL DEFAULT 0 CHECK (tax_total >= 0),
                                total          numeric(15,3) NOT NULL DEFAULT 0 CHECK (total >= 0),
                                notes          text,
                                confirmed_at   timestamptz,
                                created_by     bigint        NOT NULL REFERENCES users (id) ON DELETE RESTRICT,
                                lock_version   int           NOT NULL DEFAULT 0,
                                created_at     timestamptz   NOT NULL DEFAULT now(),
                                updated_at     timestamptz,

                                CONSTRAINT chk_po_total         CHECK (total = subtotal + tax_total),
                                CONSTRAINT chk_po_expected_date CHECK (expected_date IS NULL OR expected_date >= order_date)
);

CREATE INDEX idx_po_supplier ON purchase_order (supplier_id);
CREATE INDEX idx_po_status   ON purchase_order (status);

CREATE TABLE purchase_order_line (
                                     id                 bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                     purchase_order_id  bigint        NOT NULL REFERENCES purchase_order (id) ON DELETE CASCADE,
                                     line_no            int           NOT NULL CHECK (line_no > 0),
                                     product_id         bigint        NOT NULL REFERENCES product (id) ON DELETE RESTRICT,
                                     description        varchar(255)  NOT NULL,
                                     quantity           numeric(15,3) NOT NULL CHECK (quantity > 0),
                                     received_qty       numeric(15,3) NOT NULL DEFAULT 0,
                                     invoiced_qty       numeric(15,3) NOT NULL DEFAULT 0,
                                     unit_price         numeric(15,3) NOT NULL CHECK (unit_price >= 0),
                                     tax_rate           numeric(5,2)  NOT NULL CHECK (tax_rate >= 0),
                                     line_subtotal      numeric(15,3) NOT NULL CHECK (line_subtotal >= 0),
                                     line_tax           numeric(15,3) NOT NULL CHECK (line_tax >= 0),
                                     line_total         numeric(15,3) NOT NULL CHECK (line_total >= 0),
                                     created_at         timestamptz   NOT NULL DEFAULT now(),

                                     CONSTRAINT uq_po_line_no        UNIQUE (purchase_order_id, line_no),
                                     CONSTRAINT chk_po_line_total    CHECK (line_total = line_subtotal + line_tax),
    -- never receive or invoice more than ordered
                                     CONSTRAINT chk_po_line_received CHECK (received_qty >= 0 AND received_qty <= quantity),
                                     CONSTRAINT chk_po_line_invoiced CHECK (invoiced_qty >= 0 AND invoiced_qty <= quantity)
);

CREATE INDEX idx_po_line_product ON purchase_order_line (product_id);