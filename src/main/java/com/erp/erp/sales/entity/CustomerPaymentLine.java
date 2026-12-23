package com.erp.erp.sales.entity;

import com.erp.erp.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "customer_payment_line")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustomerPaymentLine extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_payment_id")
    private CustomerPayment customerPayment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_invoice_id")
    private CustomerInvoice customerInvoice;

    @Column(nullable = false)
    private BigDecimal amount;

    CustomerPaymentLine(CustomerPayment customerPayment, CustomerInvoice customerInvoice, BigDecimal amount) {
        this.customerPayment = customerPayment;
        this.customerInvoice = customerInvoice;
        this.amount = amount;
    }
}
