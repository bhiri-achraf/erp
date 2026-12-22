package com.erp.erp.units.entity;

import com.erp.erp.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "unit_of_measure")
@NoArgsConstructor
public class UnitOfMeasure  extends BaseEntity {
    @Column(nullable = false,unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private boolean allowsDecimal = false;

}
