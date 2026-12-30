package com.northgate.policies.quote;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import com.northgate.policies.rating.BusinessType;

public record QuoteResponse(Long id, String quoteNumber, String businessName, BusinessType businessType,
        BigDecimal insuredValue, LocalDate startDate, BigDecimal annualPremium, QuoteStatus status,
        String reviewReason, Review review, LocalDate validUntil, String createdBy, Instant createdAt, Long policyId) {

    public record Review(ReviewDecision decision, String reason, String reviewedBy, Instant reviewedAt) {
    }

    static QuoteResponse of(Quote quote, LocalDate today) {
        return new QuoteResponse(quote.getId(), quote.getQuoteNumber(), quote.getBusinessName(),
                quote.getBusinessType(), quote.getInsuredValue(), quote.getStartDate(), quote.getAnnualPremium(),
                quote.statusOn(today), quote.getReviewReason(),
                quote.getReviewDecision() == null ? null : new Review(quote.getReviewDecision(),
                        quote.getReviewComment(), quote.getReviewedBy(), quote.getReviewedAt()),
                QuoteDates.validUntil(quote.getCreatedOn()),
                quote.getCreatedBy(), quote.getCreatedAt(), quote.getPolicyId());
    }
}
