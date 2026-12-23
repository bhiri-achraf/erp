package com.erp.erp.sales.entity;

import com.erp.erp.common.entity.BaseEntity;
import com.erp.erp.common.exception.ConflictException;
import com.erp.erp.common.money.LineAmounts;
import com.erp.erp.product.entity.Product;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;


@Entity
@Table(name ="sales_order_line" )
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SalesOrderLine extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sales_order_id")
    private SalesOrder salesOrder;

    @Column(nullable = false)
    private int lineNo;


    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "product_id")
    private Product product;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private BigDecimal quantity ;

    @Column(nullable = false)
    private BigDecimal deliveredQty = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal invoicedQty = BigDecimal.ZERO;

    // delivered, but it came back before the invoice
    @Column(nullable = false)
    private BigDecimal neverInvoiceQty = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private BigDecimal taxRate;

    @Column(nullable = false)
    private BigDecimal lineSubtotal;

    @Column(nullable = false)
    private BigDecimal lineTax;

    @Column(nullable = false)
    private BigDecimal lineTotal;

    @Column(nullable = false)
    private BigDecimal discountRate;

    SalesOrderLine(SalesOrder salesOrder, int lineNo, Product product,
                   BigDecimal quantity, BigDecimal unitPrice, BigDecimal discountRate) {
        this.salesOrder = salesOrder;
        this.lineNo = lineNo;
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.discountRate = discountRate;

        // copied: the product can change later, this order can't
        this.description = product.getName();
        this.taxRate = product.getTaxRate().getRate();

        LineAmounts amounts = LineAmounts.of(quantity, unitPrice, discountRate, taxRate);
        this.lineSubtotal = amounts.subtotal();
        this.lineTax = amounts.tax();
        this.lineTotal = amounts.total();
    }

    public BigDecimal getRemainingQty() {
        return quantity.subtract(deliveredQty);
    }

    // delivered, but not on an invoice yet
    public BigDecimal getToInvoiceQty() {
        return deliveredQty.subtract(invoicedQty).subtract(neverInvoiceQty);
    }

    void markInvoiced() {
        invoicedQty = invoicedQty.add(getToInvoiceQty());
    }

    // First from what is not invoiced yet. Returns the rest: it is on an invoice, so it needs a credit note
    BigDecimal takeBack(BigDecimal back) {
        BigDecimal notInvoiced = back.min(getToInvoiceQty());
        neverInvoiceQty = neverInvoiceQty.add(notInvoiced);
        return back.subtract(notInvoiced);
    }

    void deliver(BigDecimal leaving) {
        if (leaving.compareTo(getRemainingQty()) > 0) {
            throw new ConflictException(description + ": only "
                    + getRemainingQty().stripTrailingZeros().toPlainString() + " left to deliver");
        }
        deliveredQty = deliveredQty.add(leaving);
    }
}
