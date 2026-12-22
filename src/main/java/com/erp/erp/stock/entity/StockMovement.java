package com.erp.erp.stock.entity;

import com.erp.erp.common.entity.BaseEntity;
import com.erp.erp.product.entity.Product;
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
    private StockType type ;

    @Column(nullable = false)
    private BigDecimal quantity;

    @Column(nullable = false)
    private BigDecimal unitCost;

    private String note;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by")

    private User createdBy;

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


}
