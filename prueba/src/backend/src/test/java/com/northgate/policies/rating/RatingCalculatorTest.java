package com.northgate.policies.rating;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RatingCalculatorTest {

    private final RatingCalculator calculator = new RatingCalculator();

    @ParameterizedTest(name = "R01 {0} insured {1} -> {2}")
    @CsvSource({
            "OFFICE,      100000.00,  150.00",  // minimum (raw 120.00)
            "RETAIL_SHOP, 250000.00,  525.00",
            "OFFICE,      500000.00,  600.00",  // no loading at exactly 500,000
            "OFFICE,      500001.00,  660.00",  // loading above 500,000
            "RESTAURANT,  600000.00,  2244.00",
            "WORKSHOP,    2000000.00, 9900.00",
            "OFFICE,      10000.00,   150.00",
            "RETAIL_SHOP, 100002.50,  210.01"   // 210.00525 rounds half up
    })
    void annualPremium(BusinessType type, BigDecimal insuredValue, BigDecimal expected) {
        assertThat(calculator.annualPremium(type, insuredValue)).isEqualTo(expected);
    }
}
