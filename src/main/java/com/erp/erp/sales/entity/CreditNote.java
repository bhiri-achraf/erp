package com.erp.erp.sales.entity;

import com.erp.erp.common.entity.BaseEntity;
import com.erp.erp.common.exception.NotFoundException;
import com.erp.erp.user.entity.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "credit_note")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CreditNote extends BaseEntity {
    @Column(nullable = false, unique = true)
    private String number;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_invoice_id")
    private CustomerInvoice customerInvoice;

    @Column(nullable = false)
    private LocalDate issueDate;

    @Column(nullable = false)
    private String reason;

    @Column(nullable = false)
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal taxTotal = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal total = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @OneToMany(mappedBy = "creditNote", cascade = CascadeType.PERSIST)
    @OrderBy("id")
    private List<CreditNoteLine> lines = new ArrayList<>();

    public CreditNote(String number, CustomerInvoice invoice, LocalDate issueDate, String reason, User createdBy) {
        this.number = number;
        this.customerInvoice = invoice;
        this.issueDate = issueDate;
        this.reason = reason;
        this.createdBy = createdBy;
    }

    // one call = the invoice and the credit note always say the same thing
    public void addLine(Long invoiceLineId, BigDecimal quantity) {
        CustomerInvoiceLine invoiceLine = customerInvoice.getLines().stream()
                .filter(line -> line.getId().equals(invoiceLineId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Line not found on " + customerInvoice.getNumber()));
        CreditNoteLine line = new CreditNoteLine(this, invoiceLine, quantity, invoiceLine.credit(quantity));
        customerInvoice.credit(line.getLineTotal());
        lines.add(line);
        subtotal = subtotal.add(line.getLineSubtotal());
        taxTotal = taxTotal.add(line.getLineTax());
        total = subtotal.add(taxTotal);
    }
}
