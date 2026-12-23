package com.erp.erp.sales.entity;

import com.erp.erp.common.exception.ConflictException;
import org.junit.jupiter.api.Test;

import static com.erp.erp.sales.entity.SalesFixtures.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SalesOrderTest {

    @Test
    void addsUpItsLines() {
        SalesOrder order = draftOrder("3");
        order.addLine(laptop(), qty("1"), qty("50"), qty("10"));

        assertThat(order.getSubtotal()).isEqualByComparingTo("345");
        assertThat(order.getTaxTotal()).isEqualByComparingTo("65.55");
        assertThat(order.getTotal()).isEqualByComparingTo("410.55");
    }

    @Test
    void isDeliveredInParts() {
        SalesOrder order = confirmedOrder("10");

        deliver(order, "4");
        assertThat(order.getStatus()).isEqualTo(SalesStatus.PARTIALLY_DELIVERED);

        deliver(order, "6");
        assertThat(order.getStatus()).isEqualTo(SalesStatus.DELIVERED);
    }

    @Test
    void refusesToDeliverMoreThanWhatIsLeft() {
        SalesOrder order = confirmedOrder("10");
        deliver(order, "4");

        assertThatThrownBy(() -> deliver(order, "7"))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Laptop: only 6 left to deliver");
        assertThat(order.getLines().getFirst().getDeliveredQty()).isEqualByComparingTo("4");
    }

    @Test
    void refusesToDeliverADraft() {
        SalesOrder order = draftOrder("10");

        assertThatThrownBy(() -> deliver(order, "1")).isInstanceOf(ConflictException.class);
    }

    @Test
    void canNotChangeAfterItIsConfirmed() {
        SalesOrder order = confirmedOrder("10");

        assertThatThrownBy(order::clearLines).isInstanceOf(ConflictException.class);
        assertThatThrownBy(order::confirm).isInstanceOf(ConflictException.class);
    }

    @Test
    void canNotBeCancelledWhenSomethingLeft() {
        SalesOrder order = confirmedOrder("10");
        deliver(order, "1");

        assertThatThrownBy(order::cancel).isInstanceOf(ConflictException.class);
    }

    @Test
    void canBeCancelledBefore() {
        SalesOrder order = confirmedOrder("10");

        order.cancel();

        assertThat(order.getStatus()).isEqualTo(SalesStatus.CANCELLED);
    }
}
