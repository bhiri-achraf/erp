package com.erp.erp.sales.entity;

import com.erp.erp.partner.entity.Partner;
import com.erp.erp.product.entity.Product;
import com.erp.erp.taxrate.entity.TaxRate;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;

// Ready-made objects for the tests: a laptop costs 100, with 19% tax
final class SalesFixtures {
    static final LocalDate TODAY = LocalDate.now();

    private SalesFixtures() {}

    static BigDecimal qty(String value) {
        return new BigDecimal(value);
    }

    // one line, number 1, already confirmed
    static SalesOrder confirmedOrder(String quantity) {
        SalesOrder order = draftOrder(quantity);
        order.confirm();
        return order;
    }

    static SalesOrder draftOrder(String quantity) {
        return draftOrder(quantity, "100");
    }

    static SalesOrder draftOrder(String quantity, String price) {
        Partner customer = new Partner();
        customer.setName("Client");
        customer.setPaymentTermsDays(30);

        SalesOrder order = new SalesOrder();
        order.setNumber("SO-1");
        order.setCustomer(customer);
        order.addLine(laptop(), qty(quantity), new BigDecimal(price), BigDecimal.ZERO);
        giveId(order.getLines().getFirst(), 1L);
        return order;
    }

    static Product laptop() {
        TaxRate tax = new TaxRate();
        tax.setRate(new BigDecimal("19"));
        Product laptop = new Product();
        laptop.setName("Laptop");
        laptop.setTaxRate(tax);
        return laptop;
    }

    static Delivery deliver(SalesOrder order, String quantity) {
        Delivery delivery = new Delivery("DL-1", order, TODAY, null, null);
        delivery.addLine(1L, qty(quantity));
        giveId(delivery.getLines().getFirst(), 1L);
        return delivery;
    }

    // everything that is delivered, and not invoiced yet
    static CustomerInvoice invoice(SalesOrder order) {
        return invoice(order, TODAY);
    }

    static CustomerInvoice invoice(SalesOrder order, LocalDate issueDate) {
        CustomerInvoice invoice = new CustomerInvoice("INV-1", order, issueDate, null, null);
        giveId(invoice.getLines().getFirst(), 1L);
        return invoice;
    }

    // the most used one: order, deliver and invoice this quantity
    static CustomerInvoice invoiceOf(String quantity) {
        SalesOrder order = confirmedOrder(quantity);
        deliver(order, quantity);
        return invoice(order);
    }

    // normally the database gives the id, and there is no database here
    private static void giveId(Object entity, Long id) {
        ReflectionTestUtils.setField(entity, "id", id);
    }
}
