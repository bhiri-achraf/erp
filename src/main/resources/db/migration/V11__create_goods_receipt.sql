-- what really arrived. Never edited: a mistake is corrected with a stock adjustment
CREATE TABLE goods_receipt (
                               id                 bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                               number             varchar(30) NOT NULL UNIQUE,
                               purchase_order_id  bigint      NOT NULL REFERENCES purchase_order (id) ON DELETE RESTRICT,
                               receipt_date       date        NOT NULL,
                               notes              text,
                               created_by         bigint      NOT NULL REFERENCES users (id) ON DELETE RESTRICT,
                               created_at         timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX idx_gr_po ON goods_receipt (purchase_order_id);

CREATE TABLE goods_receipt_line (
                                    id                      bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                    goods_receipt_id        bigint        NOT NULL REFERENCES goods_receipt (id) ON DELETE RESTRICT,
                                    purchase_order_line_id  bigint        NOT NULL REFERENCES purchase_order_line (id) ON DELETE RESTRICT,
                                    quantity                numeric(15,3) NOT NULL CHECK (quantity > 0),
                                    created_at              timestamptz   NOT NULL DEFAULT now(),

                                    CONSTRAINT uq_gr_line UNIQUE (goods_receipt_id, purchase_order_line_id)
);

CREATE INDEX idx_gr_line_po_line ON goods_receipt_line (purchase_order_line_id);

-- UNIQUE: one receipt line can enter the stock only once
ALTER TABLE stock_movement
    ADD COLUMN goods_receipt_line_id bigint UNIQUE REFERENCES goods_receipt_line (id) ON DELETE RESTRICT;

-- the old rule, plus: a receipt must say which receipt line it comes from
ALTER TABLE stock_movement DROP CONSTRAINT chk_movement_shape;
ALTER TABLE stock_movement ADD CONSTRAINT chk_movement_shape CHECK (
    (type = 'RECEIPT'    AND quantity > 0 AND goods_receipt_line_id IS NOT NULL)
        OR (type = 'DELIVERY'   AND quantity < 0 AND goods_receipt_line_id IS NULL)
        OR (type = 'ADJUSTMENT' AND note IS NOT NULL AND goods_receipt_line_id IS NULL)
    );