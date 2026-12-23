package com.erp.erp.sales.entity;

import com.erp.erp.common.entity.BaseEntity;
import com.erp.erp.common.exception.ConflictException;
import com.erp.erp.common.money.PaymentMethod;
import com.erp.erp.user.entity.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "customer_refund")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustomerRefund extends BaseEntity {
    @Column(nullable = false, unique = true)
    private String number;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_invoice_id")
    private CustomerInvoice customerInvoice;

    @Column(nullable = false)
    private LocalDate refundDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentMethod method;

    // the cheque number, the bank transfer number...
    private String reference;

    @Column(nullable = false)
    private BigDecimal amount;

    private String notes;

    private Instant cancelledAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by")
    private User createdBy;

    // one call = the invoice and the refund always say the same thing
    public CustomerRefund(String number, CustomerInvoice invoice, LocalDate refundDate, PaymentMethod method,
                          String reference, BigDecimal amount, String notes, User createdBy) {
        invoice.refund(amount);
        this.number = number;
        this.customerInvoice = invoice;
        this.refundDate = refundDate;
        this.method = method;
        this.reference = reference;
        this.amount = amount;
        this.notes = notes;
        this.createdBy = createdBy;
    }

    // a typing mistake, a cheque that was lost: we owe the money again
    public void cancel() {
        if (cancelledAt != null) {
            throw new ConflictException(number + " is already cancelled");
        }
        customerInvoice.takeBackRefund(amount);
        cancelledAt = Instant.now();
    }
}
