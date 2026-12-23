package com.erp.erp.sales.entity;

import com.erp.erp.common.exception.ConflictException;
import org.junit.jupiter.api.Test;

import static com.erp.erp.sales.entity.SalesFixtures.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CustomerReturnTest {

    @Test
    void isNeverInvoicedWhenItComesBackBefore() {
        SalesOrder order = confirmedOrder("10");
        Delivery delivery = deliver(order, "10");

        CustomerReturn customerReturn = takeBack(delivery, "1");

        assertThat(toCredit(customerReturn)).isEqualTo("0");
        assertThat(invoice(order).getLines().getFirst().getQuantity()).isEqualByComparingTo("9");
    }

    @Test
    void needsACreditNoteWhenItComesBackAfter() {
        SalesOrder order = confirmedOrder("10");
        Delivery delivery = deliver(order, "10");
        invoice(order);

        assertThat(toCredit(takeBack(delivery, "2"))).isEqualTo("2");
    }

    // 4 invoiced, 3 not yet, 4 come back: first the 3, then 1 from the invoice
    @Test
    void takesFirstWhatIsNotInvoiced() {
        SalesOrder order = confirmedOrder("10");
        Delivery first = deliver(order, "4");
        invoice(order);
        deliver(order, "3");

        assertThat(toCredit(takeBack(first, "4"))).isEqualTo("1");
        assertThat(order.getLines().getFirst().getToInvoiceQty()).isEqualByComparingTo("0");
    }

    @Test
    void refusesMoreThanWhatWasDelivered() {
        Delivery delivery = deliver(confirmedOrder("10"), "4");
        takeBack(delivery, "3");

        assertThatThrownBy(() -> takeBack(delivery, "2"))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Laptop: only 1 left to return");
    }

    @Test
    void canNotComeBackBeforeItLeft() {
        Delivery delivery = deliver(confirmedOrder("10"), "4");

        assertThatThrownBy(() -> new CustomerReturn("RET-1", delivery, TODAY.minusDays(1), "Broken", null))
                .isInstanceOf(ConflictException.class);
    }

    private static CustomerReturn takeBack(Delivery delivery, String quantity) {
        CustomerReturn customerReturn = new CustomerReturn("RET-1", delivery, TODAY, "Broken", null);
        customerReturn.addLine(1L, qty(quantity));
        return customerReturn;
    }

    private static String toCredit(CustomerReturn customerReturn) {
        return customerReturn.getLines().getFirst().getToCreditQty().toPlainString();
    }
}
