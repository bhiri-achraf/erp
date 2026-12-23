package com.erp.erp.common.money;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class LineAmountsTest {

    @ParameterizedTest(name = "{0} x {1}, -{2}%, tax {3}%")
    @CsvSource({
            // quantity, price, discount, tax | subtotal, tax, total
            "3,   100,    0,   19,  300.000, 57.000, 357.000",
            "3,   100,    10,  19,  270.000, 51.300, 321.300",
            "3,   100,    100, 19,  0.000,   0.000,  0.000",
            "2.5, 10,     0,   0,   25.000,  0.000,  25.000",
            "1,   33.333, 0,   7,   33.333,  2.333,  35.666", // 2.33331
            "1,   0.005,  50,  0,   0.003,   0.000,  0.003",  // 0.0025: half goes up
    })
    void countsTheLine(BigDecimal quantity, BigDecimal price, BigDecimal discount, BigDecimal tax,
                       BigDecimal subtotal, BigDecimal lineTax, BigDecimal total) {
        assertThat(LineAmounts.of(quantity, price, discount, tax))
                .isEqualTo(new LineAmounts(subtotal, lineTax, total));
    }
}
