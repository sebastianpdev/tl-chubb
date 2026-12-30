package com.northgate.policies.policy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/** Share of an annual amount for the rest of the term. Negative amounts are refunds. */
public class ProrationCalculator {

    public BigDecimal prorate(BigDecimal annualAmount, Term term, LocalDate effectiveDate) {
        return annualAmount
                .multiply(BigDecimal.valueOf(term.remainingDays(effectiveDate)))
                .divide(BigDecimal.valueOf(term.days()), 2, RoundingMode.HALF_UP);
    }
}
