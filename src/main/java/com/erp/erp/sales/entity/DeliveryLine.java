package com.erp.erp.sales.entity;

import com.erp.erp.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "delivery_line")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DeliveryLine extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "delivery_id")
    private Delivery delivery;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sales_order_line_id")
    private SalesOrderLine salesOrderLine;

    @Column(nullable = false)
    private BigDecimal quantity;

    DeliveryLine(Delivery delivery, SalesOrderLine salesOrderLine, BigDecimal quantity) {
        this.delivery = delivery;
        this.salesOrderLine = salesOrderLine;
        this.quantity = quantity;
    }
}
