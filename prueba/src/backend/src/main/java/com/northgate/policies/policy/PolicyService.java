package com.northgate.policies.policy;

import java.time.Clock;
import java.time.LocalDate;

import com.northgate.policies.quote.Quote;
import com.northgate.policies.quote.QuoteService;
import com.northgate.policies.shared.BusinessException;
import com.northgate.policies.shared.ErrorCode;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PolicyService {

    private final PolicyRepository policies;
    private final QuoteService quotes;
    private final Clock clock;

    public PolicyService(PolicyRepository policies, QuoteService quotes, Clock clock) {
        this.policies = policies;
        this.quotes = quotes;
        this.clock = clock;
    }

    @Transactional
    public PolicyDetailResponse issue(Long quoteId, String agent) {
        LocalDate today = LocalDate.now(clock);
        Quote quote = quotes.find(quoteId);
        requireIssuable(quote, today);

        Policy policy = Policy.issue(quote.getId(), quote.getBusinessName(), quote.getBusinessType(),
                quote.getInsuredValue(), quote.getAnnualPremium(), new Term(quote.getStartDate()), agent,
                clock.instant(), "Issued from quote " + quote.getQuoteNumber());
        try {
            policy = policies.saveAndFlush(policy);
        } catch (DataIntegrityViolationException e) {
            // Two requests at once: the unique constraint on quote_id lets only one through.
            throw alreadyIssued();
        }
        quote.markIssued(policy.getId());
        return PolicyDetailResponse.of(policy, today);
    }

    @Transactional(readOnly = true)
    public PolicyDetailResponse get(Long id) {
        Policy policy = policies.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Policy " + id + " does not exist."));
        return PolicyDetailResponse.of(policy, LocalDate.now(clock));
    }

    private void requireIssuable(Quote quote, LocalDate today) {
        switch (quote.statusOn(today)) {
            case ISSUED -> throw alreadyIssued();
            case EXPIRED -> throw new BusinessException(ErrorCode.QUOTE_EXPIRED,
                    "This quote has expired. Create a new quote.");
            case PENDING_REVIEW -> throw new BusinessException(ErrorCode.QUOTE_REVIEW_REQUIRED,
                    "This quote needs review before it can be issued: " + quote.getReviewReason() + ".");
            case READY -> {
                if (quote.getStartDate().isBefore(today)) {
                    throw new BusinessException(ErrorCode.START_DATE_PASSED,
                            "The start date has passed. Create a new quote.");
                }
            }
        }
    }

    private static BusinessException alreadyIssued() {
        return new BusinessException(ErrorCode.QUOTE_ALREADY_ISSUED, "A policy was already issued from this quote.");
    }
}
