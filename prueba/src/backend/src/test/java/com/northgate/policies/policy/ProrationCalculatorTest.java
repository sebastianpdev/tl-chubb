package com.northgate.policies.policy;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ProrationCalculatorTest {

    private final ProrationCalculator calculator = new ProrationCalculator();
    private final Term term = new Term(LocalDate.parse("2027-01-15"));

    @ParameterizedTest(name = "{0} from {1} -> {2}")
    @CsvSource({
            "315.00,  2027-07-15,  158.79",  // R03 additional premium
            "-315.00, 2027-07-15, -158.79",  // R03 return premium
            "-840.00, 2027-10-15, -211.73",  // R04 refund
            "-840.00, 2027-01-15, -840.00",  // R04 full refund on start date
            "0.00,    2027-07-15,    0.00"
    })
    void prorates(BigDecimal annualAmount, LocalDate effectiveDate, BigDecimal expected) {
        assertThat(calculator.prorate(annualAmount, term, effectiveDate)).isEqualTo(expected);
    }
}
