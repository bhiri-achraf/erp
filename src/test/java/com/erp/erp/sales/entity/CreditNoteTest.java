package com.erp.erp.sales.entity;

import com.erp.erp.common.exception.ConflictException;
import org.junit.jupiter.api.Test;

import static com.erp.erp.sales.entity.SalesFixtures.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CreditNoteTest {

    @Test
    void takesAPartOfTheInvoiceBack() {
        CustomerInvoice invoice = invoiceOf("3"); // 357

        CreditNote note = credit(invoice, "1");

        assertThat(note.getTotal()).isEqualByComparingTo("119");
        assertThat(invoice.getRemaining()).isEqualByComparingTo("238");
    }

    @Test
    void refusesMoreThanTheInvoice() {
        CustomerInvoice invoice = invoiceOf("3");
        credit(invoice, "2");

        assertThatThrownBy(() -> credit(invoice, "2"))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Laptop: only 1 left to credit");
    }

    // a third of the line, three times: each part is rounded, but nothing is lost
    @Test
    void smallPartsGiveExactlyTheInvoice() {
        SalesOrder order = draftOrder("1", "0.100");
        order.confirm();
        deliver(order, "1");
        CustomerInvoice invoice = invoice(order);

        credit(invoice, "0.333");
        credit(invoice, "0.333");
        credit(invoice, "0.334");

        assertThat(invoice.getAmountCredited()).isEqualByComparingTo(invoice.getTotal());
    }

    private static CreditNote credit(CustomerInvoice invoice, String quantity) {
        CreditNote note = new CreditNote("CN-1", invoice, TODAY, "Broken", null);
        note.addLine(1L, qty(quantity));
        return note;
    }
}
