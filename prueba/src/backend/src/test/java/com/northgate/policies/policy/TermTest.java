package com.northgate.policies.policy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TermTest {

    @ParameterizedTest(name = "term from {0} ends {1}, {2} days")
    @CsvSource({
            "2027-01-15, 2028-01-14, 365",
            "2027-03-01, 2028-02-29, 366",
            "2028-02-29, 2029-02-28, 366"  // A6
    })
    void endDateAndLength(LocalDate start, LocalDate end, long days) {
        Term term = new Term(start);

        assertThat(term.endDate()).isEqualTo(end);
        assertThat(term.days()).isEqualTo(days);
    }

    @Test
    void remainingDaysIncludeTheEffectiveDateAndTheEndDate() {
        Term term = new Term(LocalDate.parse("2027-01-15"));

        assertThat(term.remainingDays(term.startDate())).isEqualTo(365);
        assertThat(term.remainingDays(term.endDate())).isEqualTo(1);
    }

    @Test
    void datesOutsideTheTermHaveNoRemainingDays() {
        Term term = new Term(LocalDate.parse("2027-01-15"));

        assertThatIllegalArgumentException().isThrownBy(() -> term.remainingDays(term.startDate().minusDays(1)));
        assertThatIllegalArgumentException().isThrownBy(() -> term.remainingDays(term.endDate().plusDays(1)));
    }
}
