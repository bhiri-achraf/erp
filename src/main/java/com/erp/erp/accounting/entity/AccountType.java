package com.erp.erp.accounting.entity;

public enum AccountType {
    ASSET,      // what we have: money, what customers owe us
    LIABILITY,  // what we owe: suppliers, the VAT for the state
    EQUITY,     // what the owners put in
    REVENUE,    // what we earn
    EXPENSE     // what we spend
}
