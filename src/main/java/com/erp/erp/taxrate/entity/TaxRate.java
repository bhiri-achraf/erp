package com.erp.erp.taxrate.entity;

import com.erp.erp.common.entity.BaseUpdatedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "tax_rate")
@Getter
@Setter
@NoArgsConstructor
public class TaxRate extends BaseUpdatedEntity {

    @Column(nullable = false,unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private BigDecimal rate;

    @Column(nullable = false)
    private boolean active= true;
}
