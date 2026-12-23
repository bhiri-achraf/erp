package com.erp.erp.purchase.entity;

import com.erp.erp.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "supplier_payment_line")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SupplierPaymentLine extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_payment_id")
    private SupplierPayment supplierPayment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_bill_id")
    private SupplierBill supplierBill;

    @Column(nullable = false)
    private BigDecimal amount;

    SupplierPaymentLine(SupplierPayment supplierPayment, SupplierBill supplierBill, BigDecimal amount) {
        this.supplierPayment = supplierPayment;
        this.supplierBill = supplierBill;
        this.amount = amount;
    }
}
