CREATE TABLE sales_order (
                             id             bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                             number         varchar(30)   NOT NULL UNIQUE,
                             customer_id    bigint        NOT NULL REFERENCES partner (id) ON DELETE RESTRICT,
                             warehouse_id   bigint        NOT NULL REFERENCES warehouse (id) ON DELETE RESTRICT,
                             status         varchar(20)   NOT NULL DEFAULT 'DRAFT'
                                 CHECK (status IN ('DRAFT', 'CONFIRMED', 'PARTIALLY_DELIVERED', 'DELIVERED', 'CANCELLED')),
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

                             CONSTRAINT chk_so_total         CHECK (total = subtotal + tax_total),
                             CONSTRAINT chk_so_expected_date CHECK (expected_date IS NULL OR expected_date >= order_date)
);

CREATE INDEX idx_so_customer ON sales_order (customer_id);
CREATE INDEX idx_so_status   ON sales_order (status);

CREATE TABLE sales_order_line (
                                  id              bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                  sales_order_id  bigint        NOT NULL REFERENCES sales_order (id) ON DELETE CASCADE,
                                  line_no         int           NOT NULL CHECK (line_no > 0),
                                  product_id      bigint        NOT NULL REFERENCES product (id) ON DELETE RESTRICT,
                                  description     varchar(255)  NOT NULL,
                                  quantity        numeric(15,3) NOT NULL CHECK (quantity > 0),
                                  delivered_qty   numeric(15,3) NOT NULL DEFAULT 0,
                                  invoiced_qty    numeric(15,3) NOT NULL DEFAULT 0,
                                  unit_price      numeric(15,3) NOT NULL CHECK (unit_price >= 0),
                                  discount_rate   numeric(5,2)  NOT NULL DEFAULT 0 CHECK (discount_rate BETWEEN 0 AND 100),
                                  tax_rate        numeric(5,2)  NOT NULL CHECK (tax_rate >= 0),
                                  line_subtotal   numeric(15,3) NOT NULL CHECK (line_subtotal >= 0),
                                  line_tax        numeric(15,3) NOT NULL CHECK (line_tax >= 0),
                                  line_total      numeric(15,3) NOT NULL CHECK (line_total >= 0),
                                  created_at      timestamptz   NOT NULL DEFAULT now(),

                                  CONSTRAINT uq_so_line_no         UNIQUE (sales_order_id, line_no),
                                  CONSTRAINT chk_so_line_total     CHECK (line_total = line_subtotal + line_tax),
                                  CONSTRAINT chk_so_line_delivered CHECK (delivered_qty >= 0 AND delivered_qty <= quantity),
                                  CONSTRAINT chk_so_line_invoiced  CHECK (invoiced_qty >= 0 AND invoiced_qty <= quantity)
);

CREATE INDEX idx_so_line_product ON sales_order_line (product_id);

-- V9 only created the numbers for PO and GR
INSERT INTO number_sequence (code, prefix, current_year)
VALUES ('SALES_ORDER', 'SO', extract(YEAR FROM now())::int);