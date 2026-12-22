package com.erp.erp.purchase.entity;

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
@Table(name = "goods_receipt")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GoodsReceipt  extends BaseEntity {
    @Column(nullable = false, unique = true)
    private String number;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "purchase_order_id")
    private PurchaseOrder purchaseOrder;

    @Column(nullable = false)
    private LocalDate receiptDate;

    private String notes;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @OneToMany(mappedBy = "goodsReceipt", cascade = CascadeType.PERSIST)
    @OrderBy("id")
    private List<GoodsReceiptLine> lines = new ArrayList<>();

    public GoodsReceipt(String number, PurchaseOrder purchaseOrder, LocalDate receiptDate,
                        String notes, User createdBy) {
        this.number = number;
        this.purchaseOrder = purchaseOrder;
        this.receiptDate = receiptDate;
        this.notes = notes;
        this.createdBy = createdBy;
    }

    // one call = the order line and the receipt always say the same thing
    public void addLine(Long orderLineId, BigDecimal quantity) {
        PurchaseOrderLine orderLine = purchaseOrder.receive(orderLineId, quantity);
        lines.add(new GoodsReceiptLine(this, orderLine, quantity));
    }
}
