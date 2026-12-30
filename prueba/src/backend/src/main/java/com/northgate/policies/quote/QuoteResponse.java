package com.northgate.policies.quote;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import com.northgate.policies.rating.BusinessType;

public record QuoteResponse(Long id, String quoteNumber, String businessName, BusinessType businessType,
        BigDecimal insuredValue, LocalDate startDate, BigDecimal annualPremium, QuoteStatus status,
        String reviewReason, LocalDate validUntil, String createdBy, Instant createdAt, Long policyId) {

    static QuoteResponse of(Quote quote, LocalDate today) {
        return new QuoteResponse(quote.getId(), quote.getQuoteNumber(), quote.getBusinessName(),
                quote.getBusinessType(), quote.getInsuredValue(), quote.getStartDate(), quote.getAnnualPremium(),
                quote.statusOn(today), quote.getReviewReason(), QuoteDates.validUntil(quote.getCreatedOn()),
                quote.getCreatedBy(), quote.getCreatedAt(), quote.getPolicyId());
    }
}
