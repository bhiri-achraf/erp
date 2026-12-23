-- the document that wrote the entry. Both empty = a person wrote it
ALTER TABLE journal_entry ADD COLUMN source_type varchar(20)
    CHECK (source_type IN ('CUSTOMER_INVOICE', 'CUSTOMER_PAYMENT', 'SUPPLIER_BILL', 'SUPPLIER_PAYMENT'));
ALTER TABLE journal_entry ADD COLUMN source_id bigint;

ALTER TABLE journal_entry ADD CONSTRAINT chk_journal_source
    CHECK ((source_type IS NULL) = (source_id IS NULL));
-- a document is in the book only once
ALTER TABLE journal_entry ADD CONSTRAINT uq_journal_source UNIQUE (source_type, source_id);

-- room for "INV-2026-00001 " and a long customer name
ALTER TABLE journal_entry ALTER COLUMN description TYPE varchar(300);
