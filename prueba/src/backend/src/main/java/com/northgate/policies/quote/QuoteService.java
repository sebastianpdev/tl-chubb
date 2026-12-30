package com.northgate.policies.quote;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;

import com.northgate.policies.rating.RatingCalculator;
import com.northgate.policies.shared.BusinessException;
import com.northgate.policies.shared.ErrorCode;
import com.northgate.policies.shared.PageResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class QuoteService {

    private final QuoteRepository quotes;
    private final RatingCalculator rating;
    private final ReviewRule reviewRule;
    private final Clock clock;

    public QuoteService(QuoteRepository quotes, RatingCalculator rating, ReviewRule reviewRule, Clock clock) {
        this.quotes = quotes;
        this.rating = rating;
        this.reviewRule = reviewRule;
        this.clock = clock;
    }

    @Transactional
    public QuoteResponse create(CreateQuoteRequest request, String agent) {
        LocalDate today = LocalDate.now(clock);
        if (!QuoteDates.isStartDateAllowed(request.startDate(), today)) {
            throw new BusinessException(ErrorCode.START_DATE_OUT_OF_RANGE,
                    "The start date must be between today and 60 days ahead.");
        }
        BigDecimal premium = rating.annualPremium(request.businessType(), request.insuredValue());
        String reviewReason = reviewRule.reasonFor(request.businessType(), request.insuredValue()).orElse(null);
        Quote quote = quotes.save(new Quote(request.businessName().trim(), request.businessType(),
                request.insuredValue(), request.startDate(), premium, reviewReason, agent, today, clock.instant()));
        return QuoteResponse.of(quote, today);
    }

    @Transactional(readOnly = true)
    public QuoteResponse get(Long id) {
        return QuoteResponse.of(find(id), LocalDate.now(clock));
    }

    @Transactional
    public QuoteResponse review(Long id, ReviewRequest request, String agent) {
        LocalDate today = LocalDate.now(clock);
        Quote quote = find(id);
        quote.review(request.decision(), request.reason().trim(), agent, clock.instant(), today);
        return QuoteResponse.of(quote, today);
    }

    @Transactional(readOnly = true)
    public PageResponse<QuoteResponse> search(QuoteStatus status, int page, int size) {
        LocalDate today = LocalDate.now(clock);
        var found = quotes.search(status == null ? null : status.name(), QuoteDates.oldestValidCreation(today),
                PageResponse.newestFirst(page, size));
        return PageResponse.of(found, quote -> QuoteResponse.of(quote, today));
    }

    public Quote find(Long id) {
        return quotes.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Quote " + id + " does not exist."));
    }
}
