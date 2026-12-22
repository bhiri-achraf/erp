package com.erp.erp.product.entity;

import com.erp.erp.common.entity.BaseUpdatedEntity;
import com.erp.erp.taxrate.entity.TaxRate;
import com.erp.erp.units.entity.UnitOfMeasure;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "product")
@Getter
@Setter
@NoArgsConstructor
public class Product extends BaseUpdatedEntity {

    @Column(nullable = false, unique = true)
    private String sku;

    @Column(nullable = false)
    private String name;


    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProductType type = ProductType.GOODS;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private ProductCategory category;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uom_id")
    private UnitOfMeasure uom;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tax_rate_id")
    private TaxRate taxRate;

    @Column(nullable = false)
    private BigDecimal salePrice =BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal purchasePrice = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal averageCost  = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal reorderLevel = BigDecimal.ZERO;

    @Column(nullable = false)
    private boolean active = true;

    @Version
    @Column(nullable = false)
    private int lockVersion;

    // weighted average: 10 at 2000, then 5 at 2300 = 2100
    public void updateAverageCost(BigDecimal onHand, BigDecimal arrived, BigDecimal unitCost) {
        BigDecimal value = onHand.multiply(averageCost).add(arrived.multiply(unitCost));
        averageCost = value.divide(onHand.add(arrived), 3, RoundingMode.HALF_UP);
    }
}
