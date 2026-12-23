package com.erp.erp.accounting.service;

import com.erp.erp.accounting.entity.Account;
import com.erp.erp.accounting.entity.JournalEntry;
import com.erp.erp.accounting.entity.JournalSource;
import com.erp.erp.accounting.repository.AccountRepository;
import com.erp.erp.accounting.repository.JournalEntryRepository;
import com.erp.erp.common.money.PaymentMethod;
import com.erp.erp.product.entity.ProductType;
import com.erp.erp.purchase.entity.SupplierBill;
import com.erp.erp.purchase.entity.SupplierPayment;
import com.erp.erp.sales.entity.CreditNote;
import com.erp.erp.sales.entity.CreditNoteLine;
import com.erp.erp.sales.entity.CustomerInvoice;
import com.erp.erp.sales.entity.CustomerInvoiceLine;
import com.erp.erp.sales.entity.CustomerPayment;
import com.erp.erp.sales.entity.CustomerRefund;
import com.erp.erp.sequence.service.NumberSequenceService;
import com.erp.erp.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

// Which document writes in which account: all of it is here, in one file.
// MANDATORY: always inside the transaction of the document, so both are saved or none.
@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class AutoEntryService {
    private static final String SUPPLIERS = "401";
    private static final String CUSTOMERS = "411";
    private static final String VAT_DEDUCTIBLE = "4456";
    private static final String VAT_COLLECTED = "4457";
    private static final String BANK = "512";
    private static final String CASH = "531";
    private static final String PURCHASES = "607";
    private static final String SALES_OF_SERVICES = "706";
    private static final String SALES_OF_GOODS = "707";

    private final JournalEntryService journalEntryService;
    private final JournalEntryRepository journalEntryRepository;
    private final AccountRepository accountRepository;
    private final NumberSequenceService numberSequenceService;

    // the customer owes us the total: one part is our sale, the other is the VAT of the state
    public void write(CustomerInvoice invoice) {
        if (invoice.getTotal().signum() == 0) {
            return; // a free invoice moves no money
        }
        BigDecimal services = invoice.getLines().stream()
                .filter(line -> line.getSalesOrderLine().getProduct().getType() == ProductType.SERVICE)
                .map(CustomerInvoiceLine::getLineSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        JournalEntry entry = start(JournalSource.CUSTOMER_INVOICE, invoice.getId(), invoice.getIssueDate(),
                invoice.getNumber() + " " + invoice.getCustomerName(), invoice.getCreatedBy());
        entry.debit(account(CUSTOMERS), invoice.getTotal());
        entry.credit(account(SALES_OF_GOODS), invoice.getSubtotal().subtract(services));
        entry.credit(account(SALES_OF_SERVICES), services);
        entry.credit(account(VAT_COLLECTED), invoice.getTaxTotal());
        journalEntryService.save(entry);
    }

    // the invoice, in the other direction
    public void write(CreditNote note) {
        BigDecimal services = note.getLines().stream()
                .filter(line -> line.getCustomerInvoiceLine().getSalesOrderLine().getProduct().getType()
                        == ProductType.SERVICE)
                .map(CreditNoteLine::getLineSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        JournalEntry entry = start(JournalSource.CREDIT_NOTE, note.getId(), note.getIssueDate(),
                note.getNumber() + " " + note.getCustomerInvoice().getCustomerName(), note.getCreatedBy());
        entry.debit(account(SALES_OF_GOODS), note.getSubtotal().subtract(services));
        entry.debit(account(SALES_OF_SERVICES), services);
        entry.debit(account(VAT_COLLECTED), note.getTaxTotal());
        entry.credit(account(CUSTOMERS), note.getTotal());
        journalEntryService.save(entry);
    }

    // money comes in, and the customer owes us less
    public void write(CustomerPayment payment) {
        JournalEntry entry = start(JournalSource.CUSTOMER_PAYMENT, payment.getId(), payment.getPaymentDate(),
                payment.getNumber() + " " + payment.getCustomer().getName(), payment.getCreatedBy());
        entry.debit(moneyAccount(payment.getMethod()), payment.getAmount());
        entry.credit(account(CUSTOMERS), payment.getAmount());
        journalEntryService.save(entry);
    }

    // the payment, in the other direction
    public void write(CustomerRefund refund) {
        JournalEntry entry = start(JournalSource.CUSTOMER_REFUND, refund.getId(), refund.getRefundDate(),
                refund.getNumber() + " " + refund.getCustomerInvoice().getCustomerName(), refund.getCreatedBy());
        entry.debit(account(CUSTOMERS), refund.getAmount());
        entry.credit(moneyAccount(refund.getMethod()), refund.getAmount());
        journalEntryService.save(entry);
    }

    // we owe the total. The state gives the VAT back to us
    public void write(SupplierBill bill) {
        if (bill.getTotal().signum() == 0) {
            return;
        }
        JournalEntry entry = start(JournalSource.SUPPLIER_BILL, bill.getId(), bill.getBillDate(),
                bill.getNumber() + " " + bill.getSupplier().getName(), bill.getCreatedBy());
        entry.debit(account(PURCHASES), bill.getSubtotal());
        entry.debit(account(VAT_DEDUCTIBLE), bill.getTaxTotal());
        entry.credit(account(SUPPLIERS), bill.getTotal());
        journalEntryService.save(entry);
    }

    // money goes out, and we owe less
    public void write(SupplierPayment payment) {
        JournalEntry entry = start(JournalSource.SUPPLIER_PAYMENT, payment.getId(), payment.getPaymentDate(),
                payment.getNumber() + " " + payment.getSupplier().getName(), payment.getCreatedBy());
        entry.debit(account(SUPPLIERS), payment.getAmount());
        entry.credit(moneyAccount(payment.getMethod()), payment.getAmount());
        journalEntryService.save(entry);
    }

    // the document is cancelled. No entry = a free one, or one older than the journal
    public void takeBack(JournalSource sourceType, Long sourceId, Long userId) {
        journalEntryRepository.findBySourceTypeAndSourceId(sourceType, sourceId)
                .ifPresent(entry -> journalEntryService.takeBack(entry.getId(), userId));
    }

    private JournalEntry start(JournalSource sourceType, Long sourceId, LocalDate date, String description,
                               User user) {
        return new JournalEntry(numberSequenceService.next("JOURNAL_ENTRY"), date, description, user,
                sourceType, sourceId);
    }

    // a cheque, a card and a transfer all arrive at the bank
    private Account moneyAccount(PaymentMethod method) {
        return account(method == PaymentMethod.CASH ? CASH : BANK);
    }

    private Account account(String code) {
        return accountRepository.findByCode(code)
                .orElseThrow(() -> new IllegalStateException("No account " + code));
    }
}
