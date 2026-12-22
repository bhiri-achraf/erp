-- the BALANCE: one row per product and warehouse
CREATE TABLE stock_level (
                             id                 bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                             product_id         bigint        NOT NULL REFERENCES product (id) ON DELETE RESTRICT,
                             warehouse_id       bigint        NOT NULL REFERENCES warehouse (id) ON DELETE RESTRICT,
                             quantity_on_hand   numeric(15,3) NOT NULL DEFAULT 0 CHECK (quantity_on_hand >= 0),
                             quantity_reserved  numeric(15,3) NOT NULL DEFAULT 0 CHECK (quantity_reserved >= 0),
                             lock_version       int           NOT NULL DEFAULT 0,
                             created_at         timestamptz   NOT NULL DEFAULT now(),
                             updated_at         timestamptz,

                             CONSTRAINT uq_stock_level UNIQUE (product_id, warehouse_id)
);

-- the LEDGER: insert only, never updated or deleted
CREATE TABLE stock_movement (
                                id            bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                product_id    bigint        NOT NULL REFERENCES product (id) ON DELETE RESTRICT,
                                warehouse_id  bigint        NOT NULL REFERENCES warehouse (id) ON DELETE RESTRICT,
                                type          varchar(20)   NOT NULL CHECK (type IN ('RECEIPT', 'DELIVERY', 'ADJUSTMENT')),
                                quantity      numeric(15,3) NOT NULL CHECK (quantity <> 0),
                                unit_cost     numeric(15,3) NOT NULL DEFAULT 0 CHECK (unit_cost >= 0),
                                note          varchar(255),
                                created_by    bigint        NOT NULL REFERENCES users (id) ON DELETE RESTRICT,
                                created_at    timestamptz   NOT NULL DEFAULT now(),

    -- a receipt comes in, a delivery goes out, an adjustment needs a reason
                                CONSTRAINT chk_movement_shape CHECK (
                                    (type = 'RECEIPT'    AND quantity > 0)
                                        OR (type = 'DELIVERY'   AND quantity < 0)
                                        OR (type = 'ADJUSTMENT' AND note IS NOT NULL)
                                    )
);

CREATE INDEX idx_movement_product_wh ON stock_movement (product_id, warehouse_id, created_at);