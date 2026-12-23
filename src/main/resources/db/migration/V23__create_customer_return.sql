-- how much of each delivery line came back
ALTER TABLE delivery_line ADD COLUMN returned_qty numeric(15,3) NOT NULL DEFAULT 0;
ALTER TABLE delivery_line ADD CONSTRAINT chk_delivery_line_returned CHECK (returned_qty BETWEEN 0 AND quantity);

-- delivered, but it came back before the invoice: never invoice it
ALTER TABLE sales_order_line ADD COLUMN never_invoice_qty numeric(15,3) NOT NULL DEFAULT 0;
ALTER TABLE sales_order_line DROP CONSTRAINT chk_so_line_invoiced;
ALTER TABLE sales_order_line ADD CONSTRAINT chk_so_line_invoiced
    CHECK (invoiced_qty >= 0 AND never_invoice_qty >= 0 AND invoiced_qty + never_invoice_qty <= delivered_qty);

-- goods that came back. Never edited: a mistake is corrected with a stock adjustment
CREATE TABLE customer_return (
    id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    number       varchar(30)  NOT NULL UNIQUE,
    delivery_id  bigint       NOT NULL REFERENCES delivery (id) ON DELETE RESTRICT,
    return_date  date         NOT NULL,
    reason       varchar(255) NOT NULL,
    created_by   bigint       NOT NULL REFERENCES users (id) ON DELETE RESTRICT,
    created_at   timestamptz  NOT NULL DEFAULT now()
);

CREATE INDEX idx_return_delivery ON customer_return (delivery_id);

CREATE TABLE customer_return_line (
    id                  bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_return_id  bigint        NOT NULL REFERENCES customer_return (id) ON DELETE RESTRICT,
    delivery_line_id    bigint        NOT NULL REFERENCES delivery_line (id) ON DELETE RESTRICT,
    quantity            numeric(15,3) NOT NULL CHECK (quantity > 0),
    -- the part that is already on an invoice: it needs a credit note
    to_credit_qty       numeric(15,3) NOT NULL CHECK (to_credit_qty BETWEEN 0 AND quantity),
    created_at          timestamptz   NOT NULL DEFAULT now(),

    CONSTRAINT uq_return_line UNIQUE (customer_return_id, delivery_line_id)
);

CREATE INDEX idx_return_line_delivery_line ON customer_return_line (delivery_line_id);

-- UNIQUE: one return line can enter the stock only once
ALTER TABLE stock_movement
    ADD COLUMN customer_return_line_id bigint UNIQUE REFERENCES customer_return_line (id) ON DELETE RESTRICT;

ALTER TABLE stock_movement DROP CONSTRAINT stock_movement_type_check;
ALTER TABLE stock_movement ADD CONSTRAINT stock_movement_type_check
    CHECK (type IN ('RECEIPT', 'DELIVERY', 'RETURN', 'ADJUSTMENT'));

-- the rule of V13, plus the returns
ALTER TABLE stock_movement DROP CONSTRAINT chk_movement_shape;
ALTER TABLE stock_movement ADD CONSTRAINT chk_movement_shape CHECK (
    num_nonnulls(goods_receipt_line_id, delivery_line_id, customer_return_line_id)
        = CASE WHEN type = 'ADJUSTMENT' THEN 0 ELSE 1 END
    AND (   (type = 'RECEIPT'    AND quantity > 0 AND goods_receipt_line_id IS NOT NULL)
         OR (type = 'DELIVERY'   AND quantity < 0 AND delivery_line_id IS NOT NULL)
         OR (type = 'RETURN'     AND quantity > 0 AND customer_return_line_id IS NOT NULL)
         OR (type = 'ADJUSTMENT' AND note IS NOT NULL))
);

INSERT INTO number_sequence (code, prefix, current_year)
VALUES ('CUSTOMER_RETURN', 'RET', extract(YEAR FROM now())::int);
