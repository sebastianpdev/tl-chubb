package com.northgate.policies.quote;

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

class QuoteReviewTest {

    private static final LocalDate TODAY = LocalDate.parse("2027-01-02");
    private static final Instant NOW = Instant.parse("2027-01-02T10:00:00Z");

    private final Quote quote = quote("RESTAURANT insured above 500,000.00");

    @Test
    void anotherAgentCanApproveOrReject() {
        quote.review(ReviewDecision.APPROVE, "Checked", "Luis", NOW, TODAY);
        assertThat(quote.statusOn(TODAY)).isEqualTo(QuoteStatus.APPROVED);

        Quote other = quote("Too large");
        other.review(ReviewDecision.REJECT, "Too risky", "Luis", NOW, TODAY);
        assertThat(other.statusOn(TODAY)).isEqualTo(QuoteStatus.REJECTED);
    }

    @Test
    void theCreatorCannotReview() {
        expectCode(() -> quote.review(ReviewDecision.APPROVE, "Mine", "ANA", NOW, TODAY),
                ErrorCode.REVIEWER_IS_CREATOR);
    }

    @Test
    void theDecisionIsFinal() {
        quote.review(ReviewDecision.APPROVE, "Checked", "Luis", NOW, TODAY);

        expectCode(() -> quote.review(ReviewDecision.REJECT, "Changed my mind", "Luis", NOW, TODAY),
                ErrorCode.QUOTE_NOT_PENDING_REVIEW);
    }

    @Test
    void quotesThatNeedNoReviewCannotBeReviewed() {
        expectCode(() -> quote(null).review(ReviewDecision.APPROVE, "x", "Luis", NOW, TODAY),
                ErrorCode.QUOTE_NOT_PENDING_REVIEW);
    }

    @Test
    void reviewDoesNotExtendValidity() {
        expectCode(() -> quote.review(ReviewDecision.APPROVE, "Late", "Luis", NOW, TODAY.plusDays(31)),
                ErrorCode.QUOTE_EXPIRED);

        quote.review(ReviewDecision.APPROVE, "In time", "Luis", NOW, TODAY.plusDays(30));
        assertThat(quote.statusOn(TODAY.plusDays(31))).isEqualTo(QuoteStatus.EXPIRED);
    }

    private static Quote quote(String reviewReason) {
        return new Quote("Cafe Sol", BusinessType.RESTAURANT, new BigDecimal("600000.00"), TODAY.plusDays(13),
                new BigDecimal("2244.00"), reviewReason, "Ana", TODAY, NOW);
    }

    private static void expectCode(ThrowingCallable call, ErrorCode code) {
        assertThatExceptionOfType(BusinessException.class).isThrownBy(call)
                .extracting(BusinessException::code)
                .isEqualTo(code);
    }
}
