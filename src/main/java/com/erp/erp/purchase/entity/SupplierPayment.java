package com.erp.erp.purchase.entity;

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
@Table(name = "supplier_payment")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SupplierPayment extends BaseEntity {
    @Column(nullable = false, unique = true)
    private String number;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id")
    private Partner supplier;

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

    @OneToMany(mappedBy = "supplierPayment", cascade = CascadeType.PERSIST)
    @OrderBy("id")
    private List<SupplierPaymentLine> lines = new ArrayList<>();

    public SupplierPayment(String number, Partner supplier, LocalDate paymentDate, PaymentMethod method,
                           String reference, String notes, User createdBy) {
        this.number = number;
        this.supplier = supplier;
        this.paymentDate = paymentDate;
        this.method = method;
        this.reference = reference;
        this.notes = notes;
        this.createdBy = createdBy;
    }

    // one call = the bill and the payment always say the same thing
    public void addLine(SupplierBill bill, BigDecimal paid) {
        if (!bill.getSupplier().getId().equals(supplier.getId())) {
            throw new ConflictException(bill.getNumber() + " is not a bill of " + supplier.getName());
        }
        bill.pay(paid);
        lines.add(new SupplierPaymentLine(this, bill, paid));
        amount = amount.add(paid);
    }

    // a typing mistake, a cheque that bounced: the bills are open again
    public void cancel() {
        if (cancelledAt != null) {
            throw new ConflictException(number + " is already cancelled");
        }
        lines.forEach(line -> line.getSupplierBill().takeBack(line.getAmount()));
        cancelledAt = Instant.now();
    }
}
