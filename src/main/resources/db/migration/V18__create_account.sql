-- the chart of accounts: every amount of the journal goes to one of these
CREATE TABLE account (
    id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    -- the first digit is the class: 4 = people we owe or who owe us, 5 = money, 6 = costs, 7 = sales
    code        varchar(10)  NOT NULL UNIQUE CHECK (code ~ '^[1-9][0-9]{2,9}$'),
    name        varchar(150) NOT NULL,
    type        varchar(20)  NOT NULL CHECK (type IN ('ASSET', 'LIABILITY', 'EQUITY', 'REVENUE', 'EXPENSE')),
    -- true = the application writes to it by itself
    is_system   boolean      NOT NULL DEFAULT false,
    active      boolean      NOT NULL DEFAULT true,
    created_at  timestamptz  NOT NULL DEFAULT now(),
    updated_at  timestamptz,

    CONSTRAINT chk_account_system_active CHECK (active OR NOT is_system)
);

INSERT INTO account (code, name, type, is_system)
VALUES ('101',  'Capital',            'EQUITY',    false),
       ('401',  'Suppliers',          'LIABILITY', true),
       ('411',  'Customers',          'ASSET',     true),
       ('4456', 'VAT deductible',     'ASSET',     true),
       ('4457', 'VAT collected',      'LIABILITY', true),
       ('512',  'Bank',               'ASSET',     true),
       ('531',  'Cash',               'ASSET',     true),
       ('607',  'Purchases of goods', 'EXPENSE',   true),
       ('706',  'Sales of services',  'REVENUE',   true),
       ('707',  'Sales of goods',     'REVENUE',   true);
