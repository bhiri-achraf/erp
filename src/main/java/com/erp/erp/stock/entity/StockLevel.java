package com.erp.erp.stock.entity;

import com.erp.erp.common.entity.BaseUpdatedEntity;
import com.erp.erp.product.entity.Product;
import com.erp.erp.warehouse.entity.Warehouse;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "stock_level")
@Getter
@Setter
@NoArgsConstructor
public class StockLevel extends BaseUpdatedEntity {

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "product_id")
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "warehouse_id")
    private Warehouse warehouse;

    @Column(nullable = false)
    private BigDecimal quantityOnHand = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal quantityReserved = BigDecimal.ZERO;

    @Version
    @Column(nullable = false)
    private Integer lockVersion;

    public BigDecimal getAvailable() {
        return quantityOnHand.subtract(quantityReserved);
    }

}
