package com.erp.erp.purchase.entity;

import com.erp.erp.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "goods_receipt_line")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GoodsReceiptLine  extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "goods_receipt_id")
    private GoodsReceipt goodsReceipt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "purchase_order_line_id")
    private PurchaseOrderLine purchaseOrderLine;

    @Column(nullable = false)
    private BigDecimal quantity;

    GoodsReceiptLine(GoodsReceipt goodsReceipt, PurchaseOrderLine purchaseOrderLine, BigDecimal quantity) {
        this.goodsReceipt = goodsReceipt;
        this.purchaseOrderLine = purchaseOrderLine;
        this.quantity = quantity;
    }
}
