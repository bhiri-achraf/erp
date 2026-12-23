package com.erp.erp.sales.entity;

import com.erp.erp.common.entity.BaseEntity;
import com.erp.erp.common.exception.ConflictException;
import com.erp.erp.common.exception.NotFoundException;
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
@Table(name = "customer_return")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustomerReturn extends BaseEntity {
    @Column(nullable = false, unique = true)
    private String number;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "delivery_id")
    private Delivery delivery;

    @Column(nullable = false)
    private LocalDate returnDate;

    @Column(nullable = false)
    private String reason;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @OneToMany(mappedBy = "customerReturn", cascade = CascadeType.PERSIST)
    @OrderBy("id")
    private List<CustomerReturnLine> lines = new ArrayList<>();

    public CustomerReturn(String number, Delivery delivery, LocalDate returnDate, String reason, User createdBy) {
        if (returnDate.isBefore(delivery.getDeliveryDate())) {
            throw new ConflictException("The goods left on " + delivery.getDeliveryDate() + ": they can't come back before");
        }
        this.number = number;
        this.delivery = delivery;
        this.returnDate = returnDate;
        this.reason = reason;
        this.createdBy = createdBy;
    }

    // one call = the delivery, the order and the return always say the same thing
    public void addLine(Long deliveryLineId, BigDecimal quantity) {
        DeliveryLine deliveryLine = delivery.getLines().stream()
                .filter(l -> l.getId().equals(deliveryLineId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("This line is not in the delivery"));
        BigDecimal toCredit = deliveryLine.takeBack(quantity);
        lines.add(new CustomerReturnLine(this, deliveryLine, quantity, toCredit));
    }
}
