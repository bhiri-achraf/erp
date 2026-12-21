package com.erp.erp.common.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@MappedSuperclass
@Getter
@NoArgsConstructor
public class BaseUpdatedEntity extends BaseEntity {

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

}
