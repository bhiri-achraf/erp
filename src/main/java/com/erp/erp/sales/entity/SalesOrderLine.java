package com.erp.erp.sales.entity;

import com.erp.erp.common.entity.BaseEntity;
import com.erp.erp.common.exception.ConflictException;
import com.erp.erp.product.entity.Product;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;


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

        // 10% discount = the customer pays 90%
        BigDecimal toPay = BigDecimal.valueOf(100).subtract(discountRate);
        this.lineSubtotal = quantity.multiply(unitPrice).multiply(toPay)
                .divide(BigDecimal.valueOf(100), 3, RoundingMode.HALF_UP);
        this.lineTax = lineSubtotal.multiply(taxRate)
                .divide(BigDecimal.valueOf(100), 3, RoundingMode.HALF_UP);
        this.lineTotal = lineSubtotal.add(lineTax);
    }

    public BigDecimal getRemainingQty() {
        return quantity.subtract(deliveredQty);
    }

    void deliver(BigDecimal leaving) {
        if (leaving.compareTo(getRemainingQty()) > 0) {
            throw new ConflictException(description + ": only "
                    + getRemainingQty().stripTrailingZeros().toPlainString() + " left to deliver");
        }
        deliveredQty = deliveredQty.add(leaving);
    }
}
