package com.erp.erp.warehouse.entity;

import com.erp.erp.common.entity.BaseUpdatedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "warehouse")
@Getter
@Setter
@NoArgsConstructor
public class Warehouse extends BaseUpdatedEntity {

    @Column(nullable = false,unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    private String address;

    private String city;

    @Column(nullable = false)
    private boolean active =true;

}
