package com.erp.erp.sales.dto;

// what the user can ask for in the invoice list
public enum InvoiceFilter {
    OPEN,      // something is left to pay
    LATE,      // open, and the due date is passed
    SETTLED,   // nothing left
    TO_REFUND  // we owe the customer
}
