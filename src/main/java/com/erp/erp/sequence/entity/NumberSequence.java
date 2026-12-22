package com.erp.erp.sequence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "number_sequence")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class NumberSequence {
    @Id
    private String code;

    @Column(nullable = false,unique = true)
    private String prefix;

    @Column(nullable = false)
    private int currentYear;

    @Column(nullable = false)
    private int nextValue;

    @Column(nullable = false)
    private int padding;

    @UpdateTimestamp
    private Instant updatedAt;

    public String take(int year) {
        if (year != currentYear) {
            currentYear = year;
            nextValue = 1;
        }
        String number = String.format("%0" + padding + "d", nextValue);
        nextValue++;
        return prefix + "-" + year + "-" + number;
    }
}
