package com.erp.erp.purchase;

import com.erp.erp.product.entity.Product;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AverageCostTest {
    @Test
    void averageCostIsWeighted() {
        Product laptop = new Product();

        laptop.updateAverageCost(BigDecimal.ZERO, new BigDecimal("10"), new BigDecimal("2000"));
        assertEquals(new BigDecimal("2000.000"), laptop.getAverageCost());

        laptop.updateAverageCost(new BigDecimal("10"), new BigDecimal("5"), new BigDecimal("2300"));
        assertEquals(new BigDecimal("2100.000"), laptop.getAverageCost());
    }
}
