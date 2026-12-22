package com.erp.erp.product.entity;

import com.erp.erp.common.entity.BaseUpdatedEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "product_category")
@Getter
@Setter
@NoArgsConstructor
public class ProductCategory extends BaseUpdatedEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="parent_id")
    private ProductCategory parent;

    @Column(nullable = false)
    private String name;


}
