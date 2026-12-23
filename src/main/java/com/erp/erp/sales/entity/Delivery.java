package com.erp.erp.sales.entity;

import com.erp.erp.common.entity.BaseEntity;
import com.erp.erp.user.entity.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "delivery")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Delivery extends BaseEntity {
    @Column(nullable = false, unique = true)
    private String number;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sales_order_id")
    private SalesOrder salesOrder;

    @Column(nullable = false)
    private LocalDate deliveryDate;

    private String notes;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @OneToMany(mappedBy = "delivery", cascade = CascadeType.PERSIST)
    @OrderBy("id")
    private List<DeliveryLine> lines = new ArrayList<>();

    public Delivery(String number, SalesOrder salesOrder, LocalDate deliveryDate,
                    String notes, User createdBy) {
        this.number = number;
        this.salesOrder = salesOrder;
        this.deliveryDate = deliveryDate;
        this.notes = notes;
        this.createdBy = createdBy;
    }

    // one call = the order line and the delivery always say the same thing
    public void addLine(Long orderLineId, BigDecimal quantity) {
        SalesOrderLine orderLine = salesOrder.deliver(orderLineId, quantity);
        lines.add(new DeliveryLine(this, orderLine, quantity));
    }
}
