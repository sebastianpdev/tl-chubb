package com.northgate.policies.quote;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class QuoteDatesTest {

    private final LocalDate today = LocalDate.parse("2027-01-02");

    @ParameterizedTest(name = "R01 start today{0} days -> allowed {1}")
    @CsvSource({"-1, false", "0, true", "60, true", "61, false"})
    void startDateWindow(int offset, boolean allowed) {
        assertThat(QuoteDates.isStartDateAllowed(today.plusDays(offset), today)).isEqualTo(allowed);
    }

    @ParameterizedTest(name = "R01 {0} days after creation -> expired {1}")
    @CsvSource({"0, false", "30, false", "31, true"})
    void expiry(int age, boolean expired) {
        assertThat(QuoteDates.isExpired(today, today.plusDays(age))).isEqualTo(expired);
    }
}
