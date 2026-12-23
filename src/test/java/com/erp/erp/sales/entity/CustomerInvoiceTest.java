package com.erp.erp.sales.entity;

import com.erp.erp.common.exception.ConflictException;
import com.erp.erp.common.money.InvoiceStatus;
import org.junit.jupiter.api.Test;

import static com.erp.erp.sales.entity.SalesFixtures.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CustomerInvoiceTest {

    @Test
    void containsOnlyWhatIsDelivered() {
        SalesOrder order = confirmedOrder("10");
        deliver(order, "4");

        CustomerInvoice invoice = invoice(order);

        assertThat(invoice.getLines().getFirst().getQuantity()).isEqualByComparingTo("4");
        assertThat(invoice.getTotal()).isEqualByComparingTo("476");
    }

    @Test
    void neverInvoicesTheSameGoodsTwice() {
        SalesOrder order = confirmedOrder("10");
        deliver(order, "4");
        invoice(order);

        assertThatThrownBy(() -> invoice(order))
                .isInstanceOf(ConflictException.class)
                .hasMessage("SO-1 has nothing new to invoice");
    }

    @Test
    void isPaidInParts() {
        CustomerInvoice invoice = invoiceOf("1"); // 119
        assertThat(invoice.getStatus()).isEqualTo(InvoiceStatus.UNPAID);

        invoice.pay(qty("19"));
        assertThat(invoice.getStatus()).isEqualTo(InvoiceStatus.PARTIALLY_PAID);
        assertThat(invoice.getRemaining()).isEqualByComparingTo("100");

        invoice.pay(qty("100"));
        assertThat(invoice.getStatus()).isEqualTo(InvoiceStatus.PAID);
    }

    @Test
    void refusesMoreThanWhatIsLeft() {
        CustomerInvoice invoice = invoiceOf("1");
        invoice.pay(qty("100"));

        assertThatThrownBy(() -> invoice.pay(qty("19.001")))
                .isInstanceOf(ConflictException.class)
                .hasMessage("INV-1: only 19.000 left to pay");
        assertThat(invoice.getAmountPaid()).isEqualByComparingTo("100");
    }

    @Test
    void isLateOnlyAfterItsDueDate() {
        // the customer has 30 days
        assertThat(invoiceFrom(30).isOverdue()).as("due today").isFalse();
        assertThat(invoiceFrom(31).isOverdue()).as("due yesterday").isTrue();
    }

    @Test
    void isNeverLateWhenItIsPaid() {
        CustomerInvoice invoice = invoiceFrom(31);

        invoice.pay(qty("119"));

        assertThat(invoice.isOverdue()).isFalse();
    }

    @Test
    void owesTheCustomerWhenItIsPaidThenCredited() {
        CustomerInvoice invoice = invoiceOf("1");
        invoice.pay(qty("119"));

        invoice.credit(qty("19"));
        assertThat(invoice.getStatus()).isEqualTo(InvoiceStatus.TO_REFUND);
        assertThat(invoice.getToRefund()).isEqualByComparingTo("19");

        assertThatThrownBy(() -> invoice.refund(qty("20"))).isInstanceOf(ConflictException.class);
        invoice.refund(qty("19"));
        assertThat(invoice.getStatus()).isEqualTo(InvoiceStatus.PAID);
    }

    @Test
    void isCreditedWhenEverythingIsTakenBack() {
        CustomerInvoice invoice = invoiceOf("1");

        invoice.credit(qty("119"));

        assertThat(invoice.getStatus()).isEqualTo(InvoiceStatus.CREDITED);
    }

    private static CustomerInvoice invoiceFrom(int daysAgo) {
        SalesOrder order = confirmedOrder("1");
        deliver(order, "1");
        return invoice(order, TODAY.minusDays(daysAgo));
    }
}
