package com.erp.erp.sales.entity;

import com.erp.erp.common.entity.BaseEntity;
import com.erp.erp.common.money.LineAmounts;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

// the description and the price stay on the invoice line: it never changes
@Entity
@Table(name = "credit_note_line")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CreditNoteLine extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "credit_note_id")
    private CreditNote creditNote;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_invoice_line_id")
    private CustomerInvoiceLine customerInvoiceLine;

    @Column(nullable = false)
    private BigDecimal quantity;

    @Column(nullable = false)
    private BigDecimal lineSubtotal;

    @Column(nullable = false)
    private BigDecimal lineTax;

    @Column(nullable = false)
    private BigDecimal lineTotal;

    CreditNoteLine(CreditNote creditNote, CustomerInvoiceLine invoiceLine, BigDecimal quantity, LineAmounts amounts) {
        this.creditNote = creditNote;
        this.customerInvoiceLine = invoiceLine;
        this.quantity = quantity;
        this.lineSubtotal = amounts.subtotal();
        this.lineTax = amounts.tax();
        this.lineTotal = amounts.total();
    }
}
