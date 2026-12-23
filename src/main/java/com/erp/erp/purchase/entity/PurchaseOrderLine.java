package com.erp.erp.purchase.entity;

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
@Table(name ="purchase_order_line" )
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PurchaseOrderLine extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "purchase_order_id")
    private PurchaseOrder purchaseOrder;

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
    private BigDecimal receivedQty = BigDecimal.ZERO;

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

    PurchaseOrderLine(PurchaseOrder purchaseOrder, int lineNo, Product product,
                      BigDecimal quantity, BigDecimal unitPrice) {
        this.purchaseOrder = purchaseOrder;
        this.lineNo = lineNo;
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = unitPrice;

        // copied: the product can change later, this order can't
        this.description = product.getName();
        this.taxRate = product.getTaxRate().getRate();

        this.lineSubtotal = quantity.multiply(unitPrice).setScale(3, RoundingMode.HALF_UP);
        this.lineTax = lineSubtotal.multiply(taxRate)
                .divide(BigDecimal.valueOf(100), 3, RoundingMode.HALF_UP);
        this.lineTotal = lineSubtotal.add(lineTax);
    }
    public BigDecimal getRemainingQty() {
        return quantity.subtract(receivedQty);
    }


    void receive(BigDecimal arrived) {
        if (arrived.compareTo(getRemainingQty()) > 0) {
            throw new ConflictException(description + ": only "
                    + getRemainingQty().stripTrailingZeros().toPlainString() + " left to receive");
        }
        receivedQty = receivedQty.add(arrived);
    }

    // received, but not on a bill yet
    public BigDecimal getToBillQty() {
        return receivedQty.subtract(invoicedQty);
    }

    void bill(BigDecimal billed) {
        if (billed.compareTo(getToBillQty()) > 0) {
            throw new ConflictException(description + ": only "
                    + getToBillQty().stripTrailingZeros().toPlainString() + " received and not billed yet");
        }
        invoicedQty = invoicedQty.add(billed);
    }

    void takeBackBill(BigDecimal billed) {
        invoicedQty = invoicedQty.subtract(billed);
    }




}
