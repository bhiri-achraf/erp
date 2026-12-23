package com.erp.erp.purchase.entity;

import com.erp.erp.common.entity.BaseEntity;
import com.erp.erp.common.money.LineAmounts;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "supplier_bill_line")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SupplierBillLine extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_bill_id")
    private SupplierBill supplierBill;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "purchase_order_line_id")
    private PurchaseOrderLine purchaseOrderLine;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private BigDecimal quantity;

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

    // the price comes from the order: that's what the supplier accepted
    SupplierBillLine(SupplierBill supplierBill, PurchaseOrderLine orderLine, BigDecimal quantity) {
        this.supplierBill = supplierBill;
        this.purchaseOrderLine = orderLine;
        this.description = orderLine.getDescription();
        this.quantity = quantity;
        this.unitPrice = orderLine.getUnitPrice();
        this.taxRate = orderLine.getTaxRate();

        LineAmounts amounts = LineAmounts.of(quantity, unitPrice, BigDecimal.ZERO, taxRate);
        this.lineSubtotal = amounts.subtotal();
        this.lineTax = amounts.tax();
        this.lineTotal = amounts.total();
    }
}
