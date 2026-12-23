package com.erp.erp.purchase.entity;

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
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "supplier_bill")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SupplierBill extends BaseEntity {
    // the supplier can round the tax in another way than us
    private static final BigDecimal ROUNDING = new BigDecimal("0.010");

    @Column(nullable = false, unique = true)
    private String number;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "purchase_order_id")
    private PurchaseOrder purchaseOrder;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id")
    private Partner supplier;

    // the number printed on the supplier's paper
    @Column(nullable = false)
    private String supplierReference;

    @Column(nullable = false)
    private LocalDate billDate;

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

    private String notes;

    private Instant cancelledAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @OneToMany(mappedBy = "supplierBill", cascade = CascadeType.PERSIST)
    @OrderBy("id")
    private List<SupplierBillLine> lines = new ArrayList<>();

    public SupplierBill(String number, PurchaseOrder order, String supplierReference,
                        LocalDate billDate, LocalDate dueDate, String notes, User createdBy) {
        this.number = number;
        this.purchaseOrder = order;
        this.supplier = order.getSupplier();
        this.supplierReference = supplierReference;
        this.billDate = billDate;
        // no date on the paper: use what we agreed with this supplier
        this.dueDate = dueDate != null ? dueDate : billDate.plusDays(supplier.getPaymentTermsDays());
        this.notes = notes;
        this.createdBy = createdBy;
    }

    // one call = the order line and the bill always say the same thing
    public void addLine(Long orderLineId, BigDecimal quantity) {
        PurchaseOrderLine orderLine = purchaseOrder.bill(orderLineId, quantity);
        SupplierBillLine line = new SupplierBillLine(this, orderLine, quantity);
        lines.add(line);
        subtotal = subtotal.add(line.getLineSubtotal());
        taxTotal = taxTotal.add(line.getLineTax());
        total = subtotal.add(taxTotal);
    }

    // a price higher than the order is noticed here, before we pay it
    public void matchTotal(BigDecimal paperTotal) {
        BigDecimal difference = paperTotal.subtract(total);
        BigDecimal paperTax = taxTotal.add(difference);
        if (difference.abs().compareTo(ROUNDING) > 0 || paperTax.signum() < 0) {
            throw new ConflictException("The bill says " + paperTotal.toPlainString()
                    + ", but these goods cost " + total.toPlainString() + " at the order prices");
        }
        // only rounding: keep the supplier's total, it's what we will really pay
        taxTotal = paperTax;
        total = paperTotal;
    }

    // a typing mistake: the goods can be billed again
    public void cancel() {
        if (cancelledAt != null) {
            throw new ConflictException(number + " is already cancelled");
        }
        if (amountPaid.signum() > 0) {
            throw new ConflictException(number + " is paid. Cancel its payments first");
        }
        lines.forEach(line -> line.getPurchaseOrderLine().takeBackBill(line.getQuantity()));
        cancelledAt = Instant.now();
    }

    public BigDecimal getRemaining() {
        return total.subtract(amountPaid);
    }

    // computed, not saved: it can never disagree with the amounts
    public InvoiceStatus getStatus() {
        if (getRemaining().signum() == 0) {
            return InvoiceStatus.PAID;
        }
        return amountPaid.signum() == 0 ? InvoiceStatus.UNPAID : InvoiceStatus.PARTIALLY_PAID;
    }

    public boolean isOverdue() {
        return cancelledAt == null && getRemaining().signum() > 0 && dueDate.isBefore(LocalDate.now());
    }

    void pay(BigDecimal amount) {
        if (cancelledAt != null) {
            throw new ConflictException(number + " is cancelled: don't pay it");
        }
        if (amount.compareTo(getRemaining()) > 0) {
            throw new ConflictException(number + ": only " + getRemaining().toPlainString() + " left to pay");
        }
        amountPaid = amountPaid.add(amount);
    }

    void takeBack(BigDecimal amount) {
        amountPaid = amountPaid.subtract(amount);
    }
}
