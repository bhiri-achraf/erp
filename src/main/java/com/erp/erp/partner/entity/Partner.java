package com.erp.erp.partner.entity;

import com.erp.erp.common.entity.BaseUpdatedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "partner")
@Getter
@Setter
@NoArgsConstructor
public class Partner extends BaseUpdatedEntity {

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(name = "is_customer", nullable = false)
    private boolean customer;

    @Column(name = "is_supplier", nullable = false)
    private boolean supplier;

    @Column(unique = true)
    private String taxId;


    private String email;

    private String phone;

    private String address;
    private String city;

    private String country;


    @Column(nullable = false)
    private int paymentTermsDays = 30;

    private BigDecimal creditLimit;

    @Column(nullable = false)
    private boolean active = true;

    private String notes;


}
