package com.erp.erp.stock.entity;

import com.erp.erp.common.entity.BaseEntity;
import com.erp.erp.product.entity.Product;
import com.erp.erp.purchase.entity.GoodsReceiptLine;
import com.erp.erp.purchase.entity.PurchaseOrderLine;
import com.erp.erp.sales.entity.CustomerReturnLine;
import com.erp.erp.sales.entity.DeliveryLine;
import com.erp.erp.sales.entity.SalesOrderLine;
import com.erp.erp.user.entity.User;
import com.erp.erp.warehouse.entity.Warehouse;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "stock_movement")
@Getter

@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StockMovement extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id")
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "warehouse_id")
    private Warehouse warehouse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StockType type;

    @Column(nullable = false)
    private BigDecimal quantity;

    @Column(nullable = false)
    private BigDecimal unitCost;

    private String note;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by")
    private User createdBy;

    // only for a RECEIPT
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "goods_receipt_line_id")
    private GoodsReceiptLine goodsReceiptLine;

    // only for a DELIVERY
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "delivery_line_id")
    private DeliveryLine deliveryLine;

    // only for a RETURN
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_return_line_id")
    private CustomerReturnLine customerReturnLine;

    public StockMovement(Product product, Warehouse warehouse, StockType type,
                         BigDecimal quantity, BigDecimal unitCost, String note, User createdBy) {
        this.product = product;
        this.warehouse = warehouse;
        this.type = type;
        this.quantity = quantity;
        this.unitCost = unitCost;
        this.note = note;
        this.createdBy = createdBy;
    }

    // goods that arrived: the order line knows the product, the price and the warehouse
    public StockMovement(GoodsReceiptLine receiptLine, User createdBy) {
        PurchaseOrderLine orderLine = receiptLine.getPurchaseOrderLine();
        this.product = orderLine.getProduct();
        this.warehouse = orderLine.getPurchaseOrder().getWarehouse();
        this.type = StockType.RECEIPT;
        this.quantity = receiptLine.getQuantity();
        this.unitCost = orderLine.getUnitPrice();
        this.createdBy = createdBy;
        this.goodsReceiptLine = receiptLine;
    }

    // goods that left: a minus quantity, at what they cost us (not the sale price)
    public StockMovement(DeliveryLine deliveryLine, User createdBy) {
        SalesOrderLine orderLine = deliveryLine.getSalesOrderLine();
        this.product = orderLine.getProduct();
        this.warehouse = orderLine.getSalesOrder().getWarehouse();
        this.type = StockType.DELIVERY;
        this.quantity = deliveryLine.getQuantity().negate();
        this.unitCost = product.getAverageCost();
        this.createdBy = createdBy;
        this.deliveryLine = deliveryLine;
    }

    // goods that came back, at the cost they left with
    public StockMovement(CustomerReturnLine returnLine, BigDecimal unitCost, User createdBy) {
        SalesOrderLine orderLine = returnLine.getDeliveryLine().getSalesOrderLine();
        this.product = orderLine.getProduct();
        this.warehouse = orderLine.getSalesOrder().getWarehouse();
        this.type = StockType.RETURN;
        this.quantity = returnLine.getQuantity();
        this.unitCost = unitCost;
        this.createdBy = createdBy;
        this.customerReturnLine = returnLine;
    }
}
