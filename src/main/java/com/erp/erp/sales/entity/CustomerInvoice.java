package com.erp.erp.sales.entity;

import com.erp.erp.common.entity.BaseEntity;
import com.erp.erp.common.exception.ConflictException;
import com.erp.erp.common.money.InvoiceStatus;
import com.erp.erp.partner.entity.Partner;
import com.erp.erp.user.entity.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Entity
@Table(name = "customer_invoice")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustomerInvoice extends BaseEntity {
    @Column(nullable = false, unique = true)
    private String number;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sales_order_id")
    private SalesOrder salesOrder;

    @Column(nullable = false)
    private String customerName;

    private String customerTaxId;

    private String customerAddress;

    @Column(nullable = false)
    private LocalDate issueDate;

    @Column(nullable = false)
    private LocalDate dueDate;

    @Column(nullable = false)
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal taxTotal = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal total = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal amountPaid = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal amountCredited = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal amountRefunded = BigDecimal.ZERO;

    private String notes;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @OneToMany(mappedBy = "customerInvoice", cascade = CascadeType.PERSIST)
    @OrderBy("id")
    private List<CustomerInvoiceLine> lines = new ArrayList<>();

    // everything that was delivered and is not on an invoice yet
    public CustomerInvoice(String number, SalesOrder order, LocalDate issueDate, String notes, User createdBy) {
        Partner customer = order.getCustomer();
        this.number = number;
        this.salesOrder = order;
        this.customerName = customer.getName();
        this.customerTaxId = customer.getTaxId();
        this.customerAddress = addressOf(customer);
        this.issueDate = issueDate;
        this.dueDate = issueDate.plusDays(customer.getPaymentTermsDays());
        this.notes = notes;
        this.createdBy = createdBy;

        order.getLines().stream()
                .filter(line -> line.getToInvoiceQty().signum() > 0)
                .forEach(this::addLine);
        if (lines.isEmpty()) {
            throw new ConflictException(order.getNumber() + " has nothing new to invoice");
        }
    }

    private void addLine(SalesOrderLine orderLine) {
        CustomerInvoiceLine line = new CustomerInvoiceLine(this, orderLine, orderLine.getToInvoiceQty());
        orderLine.markInvoiced();
        lines.add(line);
        subtotal = subtotal.add(line.getLineSubtotal());
        taxTotal = taxTotal.add(line.getLineTax());
        total = subtotal.add(taxTotal);
    }

    // below 0 = we owe the customer
    public BigDecimal getRemaining() {
        return total.subtract(amountPaid).subtract(amountCredited).add(amountRefunded);
    }

    public BigDecimal getToRefund() {
        return getRemaining().negate().max(BigDecimal.ZERO);
    }

    // computed, not saved: it can never disagree with the amounts
    public InvoiceStatus getStatus() {
        if (getRemaining().signum() < 0) {
            return InvoiceStatus.TO_REFUND;
        }
        if (getRemaining().signum() == 0) {
            boolean allCredited = amountCredited.signum() > 0 && amountCredited.compareTo(total) == 0;
            return allCredited ? InvoiceStatus.CREDITED : InvoiceStatus.PAID;
        }
        return amountPaid.signum() == 0 ? InvoiceStatus.UNPAID : InvoiceStatus.PARTIALLY_PAID;
    }

    public boolean isOverdue() {
        return getRemaining().signum() > 0 && dueDate.isBefore(LocalDate.now());
    }

    void pay(BigDecimal amount) {
        if (amount.compareTo(getRemaining()) > 0) {
            throw new ConflictException(number + ": only " + getRemaining().max(BigDecimal.ZERO).toPlainString()
                    + " left to pay");
        }
        amountPaid = amountPaid.add(amount);
    }

    // The customer owes us less, without paying. Each line checks its quantity, so it's never more than the total
    void credit(BigDecimal amount) {
        amountCredited = amountCredited.add(amount);
    }

    void refund(BigDecimal amount) {
        if (amount.compareTo(getToRefund()) > 0) {
            throw new ConflictException(number + ": only " + getToRefund().toPlainString() + " to give back");
        }
        amountRefunded = amountRefunded.add(amount);
    }

    void takeBackRefund(BigDecimal amount) {
        amountRefunded = amountRefunded.subtract(amount);
    }

    void takeBack(BigDecimal amount) {
        amountPaid = amountPaid.subtract(amount);
    }

    // "12 Main street, Tunis, Tunisia", without the empty parts
    private static String addressOf(Partner customer) {
        String address = Stream.of(customer.getAddress(), customer.getCity(), customer.getCountry())
                .filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
        return address.isEmpty() ? null : address;
    }
}
