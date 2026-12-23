package com.erp.erp.sales.entity;

import com.erp.erp.common.entity.BaseEntity;
import com.erp.erp.common.exception.ConflictException;
import com.erp.erp.common.money.LineAmounts;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "customer_invoice_line")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustomerInvoiceLine extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_invoice_id")
    private CustomerInvoice customerInvoice;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sales_order_line_id")
    private SalesOrderLine salesOrderLine;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private BigDecimal quantity;

    @Column(nullable = false)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private BigDecimal discountRate;

    @Column(nullable = false)
    private BigDecimal taxRate;

    @Column(nullable = false)
    private BigDecimal lineSubtotal;

    @Column(nullable = false)
    private BigDecimal lineTax;

    @Column(nullable = false)
    private BigDecimal lineTotal;

    @Column(nullable = false)
    private BigDecimal creditedQty = BigDecimal.ZERO;

    // the price comes from the order, never from the product: that's what the customer accepted
    CustomerInvoiceLine(CustomerInvoice customerInvoice, SalesOrderLine orderLine, BigDecimal quantity) {
        this.customerInvoice = customerInvoice;
        this.salesOrderLine = orderLine;
        this.description = orderLine.getDescription();
        this.quantity = quantity;
        this.unitPrice = orderLine.getUnitPrice();
        this.discountRate = orderLine.getDiscountRate();
        this.taxRate = orderLine.getTaxRate();

        LineAmounts amounts = LineAmounts.of(quantity, unitPrice, discountRate, taxRate);
        this.lineSubtotal = amounts.subtotal();
        this.lineTax = amounts.tax();
        this.lineTotal = amounts.total();
    }

    public BigDecimal getToCreditQty() {
        return quantity.subtract(creditedQty);
    }

    // The money of this part = what is credited after - what was credited before.
    // So three small credit notes give exactly the line, without 0.001 lost in the rounding.
    LineAmounts credit(BigDecimal part) {
        if (part.compareTo(getToCreditQty()) > 0) {
            throw new ConflictException(description + ": only "
                    + getToCreditQty().stripTrailingZeros().toPlainString() + " left to credit");
        }
        LineAmounts before = LineAmounts.of(creditedQty, unitPrice, discountRate, taxRate);
        creditedQty = creditedQty.add(part);
        return LineAmounts.of(creditedQty, unitPrice, discountRate, taxRate).minus(before);
    }
}
