package com.northgate.policies.policy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import com.northgate.policies.rating.BusinessType;
import com.northgate.policies.shared.BusinessException;
import com.northgate.policies.shared.ErrorCode;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;

class PolicyTest {

    private static final LocalDate TODAY = date("2027-01-02");
    private static final Instant NOW = Instant.parse("2027-01-02T10:00:00Z");

    private final ProrationCalculator proration = new ProrationCalculator();

    /** Retail, 250,000, 525.00, 2027-01-15 to 2028-01-14. */
    private final Policy policy = Policy.issue(1L, "Corner Shop", BusinessType.RETAIL_SHOP,
            new BigDecimal("250000.00"), new BigDecimal("525.00"), new Term(date("2027-01-15")), "Ana", NOW,
            "Issued");

    @Test
    void endorsementAddsAVersionAndAProratedMovement() {
        endorse("400000", "840.00", "2027-07-15");

        assertThat(policy.getVersions()).hasSize(2);
        assertThat(lastAmount()).isEqualByComparingTo("158.79");
        assertThat(policy.premiumInForceOn(date("2027-07-14"))).isEqualByComparingTo("525.00");
        assertThat(policy.premiumInForceOn(date("2027-07-15"))).isEqualByComparingTo("840.00");
    }

    @Test
    void cancellationRefundsThePremiumInForceAndKeepsEarlierMovements() {
        endorse("400000", "840.00", "2027-07-15");

        cancel("2027-10-15");

        assertThat(lastAmount()).isEqualByComparingTo("-211.73");
        assertThat(policy.getMovements()).extracting(PremiumMovement::getAmount)
                .containsExactly(new BigDecimal("525.00"), new BigDecimal("158.79"), new BigDecimal("-211.73"));
        assertThat(policy.statusOn(TODAY)).isEqualTo(PolicyStatus.CANCELLED);
        assertThat(policy.premiumInForceOn(date("2027-10-15"))).isEqualByComparingTo("0");
    }

    @Test
    void cancellationOnTheStartDateRefundsEverything() {
        cancel("2027-01-15");

        assertThat(lastAmount()).isEqualByComparingTo("-525.00");
    }

    @Test
    void refusesDatesOutsideTheTermOrBeforeToday() {
        expectCode(() -> cancel("2027-01-14"), ErrorCode.EFFECTIVE_DATE_OUT_OF_RANGE);
        expectCode(() -> cancel("2028-01-15"), ErrorCode.EFFECTIVE_DATE_OUT_OF_RANGE);
        expectCode(() -> policy.cancel(change("2027-03-01", date("2027-03-02")), proration),
                ErrorCode.EFFECTIVE_DATE_OUT_OF_RANGE);
    }

    @Test
    void keepsEffectiveDatesInOrder() {
        endorse("400000", "840.00", "2027-07-15");

        expectCode(() -> endorse("300000", "630.00", "2027-07-14"),
                ErrorCode.EFFECTIVE_DATE_BEFORE_LATEST_VERSION);
        expectCode(() -> cancel("2027-07-14"), ErrorCode.EFFECTIVE_DATE_BEFORE_LATEST_VERSION);
        endorse("300000", "630.00", "2027-07-15"); // the same date is allowed
        assertThat(policy.premiumInForceOn(date("2027-07-15"))).isEqualByComparingTo("630.00");
    }

    @Test
    void refusesAnUnchangedInsuredValue() {
        expectCode(() -> endorse("250000.00", "525.00", "2027-02-01"), ErrorCode.INSURED_VALUE_UNCHANGED);
    }

    @Test
    void cancelledAndExpiredPoliciesCannotChange() {
        cancel("2027-02-01");
        expectCode(() -> endorse("400000", "840.00", "2027-03-01"), ErrorCode.POLICY_NOT_ACTIVE);
        expectCode(() -> cancel("2027-03-01"), ErrorCode.POLICY_NOT_ACTIVE);

        Policy expired = Policy.issue(2L, "Old", BusinessType.OFFICE, new BigDecimal("100000.00"),
                new BigDecimal("150.00"), new Term(date("2025-01-01")), "Ana", NOW, "Issued");
        expectCode(() -> expired.cancel(change("2027-01-02", TODAY), proration), ErrorCode.POLICY_NOT_ACTIVE);
    }

    private void endorse(String insuredValue, String annualPremium, String effectiveDate) {
        policy.endorse(new BigDecimal(insuredValue), new BigDecimal(annualPremium), change(effectiveDate, TODAY),
                proration);
    }

    private void cancel(String effectiveDate) {
        policy.cancel(change(effectiveDate, TODAY), proration);
    }

    private static PolicyChange change(String effectiveDate, LocalDate today) {
        return new PolicyChange(date(effectiveDate), today, "Luis", NOW, "Because");
    }

    private BigDecimal lastAmount() {
        return policy.getMovements().get(policy.getMovements().size() - 1).getAmount();
    }

    private static void expectCode(ThrowingCallable call, ErrorCode code) {
        assertThatExceptionOfType(BusinessException.class).isThrownBy(call)
                .extracting(BusinessException::code)
                .isEqualTo(code);
    }

    private static LocalDate date(String value) {
        return LocalDate.parse(value);
    }
}
