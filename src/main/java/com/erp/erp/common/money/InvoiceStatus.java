package com.erp.erp.common.money;

public enum InvoiceStatus {
    UNPAID,
    PARTIALLY_PAID,
    PAID,
    CREDITED, // a credit note took everything back
    TO_REFUND // the customer paid too much: we owe them
}
