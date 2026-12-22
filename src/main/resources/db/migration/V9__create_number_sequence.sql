CREATE TABLE number_sequence (
                                 code          varchar(20) PRIMARY KEY,
                                 prefix        varchar(10) NOT NULL UNIQUE,
                                 current_year  int         NOT NULL,
                                 next_value    bigint      NOT NULL DEFAULT 1 CHECK (next_value > 0),
                                 padding       int         NOT NULL DEFAULT 5 CHECK (padding BETWEEN 1 AND 10),
                                 updated_at    timestamptz
);

INSERT INTO number_sequence (code, prefix, current_year)
VALUES ('PURCHASE_ORDER', 'PO', extract(YEAR FROM now())::int),
       ('GOODS_RECEIPT',  'GR', extract(YEAR FROM now())::int);