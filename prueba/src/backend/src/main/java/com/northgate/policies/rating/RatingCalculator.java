package com.northgate.policies.rating;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Annual premium: rate, then large-value loading, then minimum; rounded once. */
public class RatingCalculator {

    private static final BigDecimal LARGE_VALUE_THRESHOLD = new BigDecimal("500000");
    private static final BigDecimal LARGE_VALUE_FACTOR = new BigDecimal("1.10");
    private static final BigDecimal MINIMUM_PREMIUM = new BigDecimal("150.00");

    public BigDecimal annualPremium(BusinessType type, BigDecimal insuredValue) {
        BigDecimal premium = insuredValue.multiply(type.ratePerThousand()).movePointLeft(3);
        if (insuredValue.compareTo(LARGE_VALUE_THRESHOLD) > 0) {
            premium = premium.multiply(LARGE_VALUE_FACTOR);
        }
        return premium.max(MINIMUM_PREMIUM).setScale(2, RoundingMode.HALF_UP);
    }
}
