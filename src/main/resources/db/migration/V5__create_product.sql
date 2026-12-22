CREATE TABLE product_category (
                                  id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                  parent_id   bigint REFERENCES product_category (id) ON DELETE RESTRICT,
                                  name        varchar(150) NOT NULL,
                                  created_at  timestamptz  NOT NULL DEFAULT now(),
                                  updated_at  timestamptz,

                                  CONSTRAINT chk_category_not_own_parent CHECK (parent_id <> id)
);

-- no two categories with the same name under the same parent (0 = top level)
CREATE UNIQUE INDEX uq_category_name ON product_category (coalesce(parent_id, 0), lower(name));

CREATE TABLE product (
                         id              bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                         sku             varchar(50)   NOT NULL UNIQUE,
                         name            varchar(255)  NOT NULL,
                         description     text,
                         type            varchar(10)   NOT NULL DEFAULT 'GOODS' CHECK (type IN ('GOODS', 'SERVICE')),
                         category_id     bigint REFERENCES product_category (id) ON DELETE SET NULL,
                         uom_id          bigint        NOT NULL REFERENCES unit_of_measure (id) ON DELETE RESTRICT,
                         tax_rate_id     bigint        NOT NULL REFERENCES tax_rate (id) ON DELETE RESTRICT,
                         sale_price      numeric(15,3) NOT NULL DEFAULT 0 CHECK (sale_price >= 0),
                         purchase_price  numeric(15,3) NOT NULL DEFAULT 0 CHECK (purchase_price >= 0),
                         average_cost    numeric(15,3) NOT NULL DEFAULT 0 CHECK (average_cost >= 0),
                         reorder_level   numeric(15,3) NOT NULL DEFAULT 0 CHECK (reorder_level >= 0),
                         active          boolean       NOT NULL DEFAULT true,
                         lock_version    int           NOT NULL DEFAULT 0,
                         created_at      timestamptz   NOT NULL DEFAULT now(),
                         updated_at      timestamptz
);

CREATE INDEX idx_product_category ON product (category_id);
CREATE INDEX idx_product_name     ON product (lower(name));