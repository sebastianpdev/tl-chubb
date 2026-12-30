package com.northgate.policies.quote;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import com.northgate.policies.rating.BusinessType;

/** R07: which quotes a second agent must review. Thresholds come from configuration. */
public class ReviewRule {

    private final BigDecimal maxInsuredValue;
    private final Set<BusinessType> highRiskTypes;
    private final BigDecimal highRiskMaxInsuredValue;

    public ReviewRule(BigDecimal maxInsuredValue, Set<BusinessType> highRiskTypes,
            BigDecimal highRiskMaxInsuredValue) {
        this.maxInsuredValue = maxInsuredValue;
        this.highRiskTypes = Set.copyOf(highRiskTypes);
        this.highRiskMaxInsuredValue = highRiskMaxInsuredValue;
    }

    /** Empty when no review is needed. */
    public Optional<String> reasonFor(BusinessType type, BigDecimal insuredValue) {
        if (highRiskTypes.contains(type) && insuredValue.compareTo(highRiskMaxInsuredValue) > 0) {
            return Optional.of(type + " insured above " + amount(highRiskMaxInsuredValue));
        }
        if (insuredValue.compareTo(maxInsuredValue) > 0) {
            return Optional.of("Insured value above " + amount(maxInsuredValue));
        }
        return Optional.empty();
    }

    private static String amount(BigDecimal value) {
        return String.format(Locale.ROOT, "%,.2f", value);
    }
}
