package com.erp.erp.sales.entity;

import com.erp.erp.common.entity.BaseEntity;
import com.erp.erp.common.exception.ConflictException;
import com.erp.erp.common.money.PaymentMethod;
import com.erp.erp.partner.entity.Partner;
import com.erp.erp.user.entity.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customer_payment")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustomerPayment extends BaseEntity {
    @Column(nullable = false, unique = true)
    private String number;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id")
    private Partner customer;

    @Column(nullable = false)
    private LocalDate paymentDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentMethod method;

    // the cheque number, the bank transfer number...
    private String reference;

    @Column(nullable = false)
    private BigDecimal amount = BigDecimal.ZERO;

    private String notes;

    private Instant cancelledAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @OneToMany(mappedBy = "customerPayment", cascade = CascadeType.PERSIST)
    @OrderBy("id")
    private List<CustomerPaymentLine> lines = new ArrayList<>();

    public CustomerPayment(String number, Partner customer, LocalDate paymentDate, PaymentMethod method,
                           String reference, String notes, User createdBy) {
        this.number = number;
        this.customer = customer;
        this.paymentDate = paymentDate;
        this.method = method;
        this.reference = reference;
        this.notes = notes;
        this.createdBy = createdBy;
    }

    // one call = the invoice and the payment always say the same thing
    public void addLine(CustomerInvoice invoice, BigDecimal paid) {
        if (!invoice.getSalesOrder().getCustomer().getId().equals(customer.getId())) {
            throw new ConflictException(invoice.getNumber() + " is not an invoice of " + customer.getName());
        }
        invoice.pay(paid);
        lines.add(new CustomerPaymentLine(this, invoice, paid));
        amount = amount.add(paid);
    }

    // a typing mistake, a cheque that bounced: the invoices are open again
    public void cancel() {
        if (cancelledAt != null) {
            throw new ConflictException(number + " is already cancelled");
        }
        lines.forEach(line -> line.getCustomerInvoice().takeBack(line.getAmount()));
        cancelledAt = Instant.now();
    }
}
