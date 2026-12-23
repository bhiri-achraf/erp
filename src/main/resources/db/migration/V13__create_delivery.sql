-- what really left. Never edited: a mistake is corrected with a stock adjustment
CREATE TABLE delivery (
    id              bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    number          varchar(30) NOT NULL UNIQUE,
    sales_order_id  bigint      NOT NULL REFERENCES sales_order (id) ON DELETE RESTRICT,
    delivery_date   date        NOT NULL,
    notes           text,
    created_by      bigint      NOT NULL REFERENCES users (id) ON DELETE RESTRICT,
    created_at      timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX idx_delivery_so ON delivery (sales_order_id);

CREATE TABLE delivery_line (
    id                   bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    delivery_id          bigint        NOT NULL REFERENCES delivery (id) ON DELETE RESTRICT,
    sales_order_line_id  bigint        NOT NULL REFERENCES sales_order_line (id) ON DELETE RESTRICT,
    quantity             numeric(15,3) NOT NULL CHECK (quantity > 0),
    created_at           timestamptz   NOT NULL DEFAULT now(),

    CONSTRAINT uq_delivery_line UNIQUE (delivery_id, sales_order_line_id)
);

CREATE INDEX idx_delivery_line_so_line ON delivery_line (sales_order_line_id);

-- UNIQUE: one delivery line can leave the stock only once
ALTER TABLE stock_movement
    ADD COLUMN delivery_line_id bigint UNIQUE REFERENCES delivery_line (id) ON DELETE RESTRICT;

-- the rule of V11, plus: a delivery must say which delivery line it comes from
ALTER TABLE stock_movement DROP CONSTRAINT chk_movement_shape;
ALTER TABLE stock_movement ADD CONSTRAINT chk_movement_shape CHECK (
       (type = 'RECEIPT'    AND quantity > 0 AND goods_receipt_line_id IS NOT NULL AND delivery_line_id IS NULL)
    OR (type = 'DELIVERY'   AND quantity < 0 AND delivery_line_id IS NOT NULL AND goods_receipt_line_id IS NULL)
    OR (type = 'ADJUSTMENT' AND note IS NOT NULL AND goods_receipt_line_id IS NULL AND delivery_line_id IS NULL)
);

INSERT INTO number_sequence (code, prefix, current_year)
VALUES ('DELIVERY', 'DL', extract(YEAR FROM now())::int);
