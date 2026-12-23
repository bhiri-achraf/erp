package com.erp.erp.accounting.entity;

import com.erp.erp.common.entity.BaseUpdatedEntity;
import com.erp.erp.common.exception.ConflictException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "account")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Account extends BaseUpdatedEntity {

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountType type;

    // true = the application writes to it by itself. Only a migration can decide that
    @Column(name = "is_system", nullable = false)
    private boolean system;

    @Column(nullable = false)
    private boolean active;

    public Account(String code, String name, AccountType type, boolean active) {
        this.code = code;
        this.name = name;
        this.type = type;
        this.active = active;
    }

    public void update(String code, String name, AccountType type, boolean active) {
        // the application looks for "411": with another code it would not find it
        if (system && (!this.code.equals(code) || this.type != type || !active)) {
            throw new ConflictException("The application uses account " + this.code + ": only its name can change");
        }
        this.code = code;
        this.name = name;
        this.type = type;
        this.active = active;
    }
}
