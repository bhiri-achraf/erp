CREATE TABLE unit_of_measure (
                                 id              bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                 code            varchar(10) NOT NULL UNIQUE,
                                 name            varchar(50) NOT NULL,
                                 allows_decimal  boolean     NOT NULL DEFAULT false,
                                 created_at      timestamptz NOT NULL DEFAULT now()
);

INSERT INTO unit_of_measure (code, name, allows_decimal)
VALUES ('PCS',  'Piece',    false),
       ('BOX',  'Box',      false),
       ('KG',   'Kilogram', true),
       ('L',    'Litre',    true),
       ('M',    'Metre',    true),
       ('HOUR', 'Hour',     true);

CREATE TABLE tax_rate (
                          id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                          code        varchar(20)  NOT NULL UNIQUE,
                          name        varchar(100) NOT NULL,
                          rate        numeric(5,2) NOT NULL CHECK (rate >= 0 AND rate < 100),
                          active      boolean      NOT NULL DEFAULT true,
                          created_at  timestamptz  NOT NULL DEFAULT now(),
                          updated_at  timestamptz
);

INSERT INTO tax_rate (code, name, rate)
VALUES ('VAT19',  'VAT 19 %', 19.00),
       ('VAT13',  'VAT 13 %', 13.00),
       ('VAT7',   'VAT 7 %',   7.00),
       ('EXEMPT', 'No VAT',    0.00);