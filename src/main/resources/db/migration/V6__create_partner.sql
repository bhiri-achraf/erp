CREATE TABLE partner (
                         id                  bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                         code                varchar(20)   NOT NULL UNIQUE,
                         name                varchar(255)  NOT NULL,
                         is_customer         boolean       NOT NULL DEFAULT false,
                         is_supplier         boolean       NOT NULL DEFAULT false,
                         tax_id              varchar(50)   UNIQUE,
                         email               varchar(255),
                         phone               varchar(30),
                         address             varchar(255),
                         city                varchar(100),
                         country             varchar(100),
                         payment_terms_days  int           NOT NULL DEFAULT 30 CHECK (payment_terms_days >= 0),
                         credit_limit        numeric(15,3) CHECK (credit_limit >= 0),
                         active              boolean       NOT NULL DEFAULT true,
                         notes               text,
                         created_at          timestamptz   NOT NULL DEFAULT now(),
                         updated_at          timestamptz,

                         CONSTRAINT chk_partner_has_a_role CHECK (is_customer OR is_supplier)
);

CREATE INDEX idx_partner_name ON partner (lower(name));