package com.northgate.policies.quote;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.Set;

import com.northgate.policies.rating.BusinessType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ReviewRuleTest {

    private final ReviewRule rule = new ReviewRule(new BigDecimal("1000000"),
            Set.of(BusinessType.RESTAURANT, BusinessType.WORKSHOP), new BigDecimal("500000"));

    @ParameterizedTest(name = "R07 {0} insured {1} -> review {2}")
    @CsvSource({
            "OFFICE,     1000000.00, false",
            "OFFICE,     1000000.01, true",
            "WORKSHOP,   500000.00,  false",
            "RESTAURANT, 500000.01,  true"
    })
    void flagsQuotes(BusinessType type, BigDecimal insuredValue, boolean review) {
        assertThat(rule.reasonFor(type, insuredValue).isPresent()).isEqualTo(review);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "RESTAURANT | 600000  | RESTAURANT insured above 500,000.00",
            "OFFICE     | 1500000 | Insured value above 1,000,000.00"
    })
    void explainsWhy(BusinessType type, BigDecimal insuredValue, String reason) {
        assertThat(rule.reasonFor(type, insuredValue)).contains(reason);
    }
}
