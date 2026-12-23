package com.erp.erp.sales.entity;

import com.erp.erp.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "customer_return_line")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustomerReturnLine extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_return_id")
    private CustomerReturn customerReturn;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "delivery_line_id")
    private DeliveryLine deliveryLine;

    @Column(nullable = false)
    private BigDecimal quantity;

    // already on an invoice: it needs a credit note
    @Column(nullable = false)
    private BigDecimal toCreditQty;

    CustomerReturnLine(CustomerReturn customerReturn, DeliveryLine deliveryLine,
                       BigDecimal quantity, BigDecimal toCreditQty) {
        this.customerReturn = customerReturn;
        this.deliveryLine = deliveryLine;
        this.quantity = quantity;
        this.toCreditQty = toCreditQty;
    }
}
