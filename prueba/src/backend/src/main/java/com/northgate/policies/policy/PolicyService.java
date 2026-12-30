package com.northgate.policies.policy;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Locale;

import com.northgate.policies.quote.Quote;
import com.northgate.policies.quote.QuoteService;
import com.northgate.policies.rating.RatingCalculator;
import com.northgate.policies.shared.BusinessException;
import com.northgate.policies.shared.ErrorCode;
import com.northgate.policies.shared.PageResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PolicyService {

    private final PolicyRepository policies;
    private final QuoteService quotes;
    private final RatingCalculator rating;
    private final ProrationCalculator proration;
    private final Clock clock;

    public PolicyService(PolicyRepository policies, QuoteService quotes, RatingCalculator rating,
            ProrationCalculator proration, Clock clock) {
        this.rating = rating;
        this.proration = proration;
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
        Policy policy = policies.findById(id).orElseThrow(() -> notFound(id));
        return PolicyDetailResponse.of(policy, LocalDate.now(clock));
    }

    @Transactional(readOnly = true)
    public PageResponse<PolicySummaryResponse> search(String text, PolicyStatus status, int page, int size) {
        LocalDate today = LocalDate.now(clock);
        var found = policies.search(containsPattern(text), status == null ? null : status.name(), today,
                PageResponse.newestFirst(page, size));
        return PageResponse.of(found, policy -> PolicySummaryResponse.of(policy, today));
    }

    /** A LIKE pattern in which the user's %, _ and ! are ordinary characters. */
    private static String containsPattern(String text) {
        String escaped = text == null ? "" : text.trim().toLowerCase(Locale.ROOT)
                .replace("!", "!!").replace("%", "!%").replace("_", "!_");
        return "%" + escaped + "%";
    }

    @Transactional
    public PolicyDetailResponse endorse(Long id, EndorsementRequest request, String agent) {
        LocalDate today = LocalDate.now(clock);
        Policy policy = policies.findWithLockById(id).orElseThrow(() -> notFound(id));
        BigDecimal annualPremium = rating.annualPremium(policy.getBusinessType(), request.insuredValue());
        policy.endorse(request.insuredValue(), annualPremium,
                change(request.effectiveDate(), today, agent, request.reason()), proration);
        return PolicyDetailResponse.of(policy, today); // saved on commit by JPA
    }

    @Transactional
    public PolicyDetailResponse cancel(Long id, CancellationRequest request, String agent) {
        LocalDate today = LocalDate.now(clock);
        Policy policy = policies.findWithLockById(id).orElseThrow(() -> notFound(id));
        policy.cancel(change(request.effectiveDate(), today, agent, request.reason()), proration);
        return PolicyDetailResponse.of(policy, today); // saved on commit by JPA
    }

    private PolicyChange change(LocalDate effectiveDate, LocalDate today, String agent, String reason) {
        return new PolicyChange(effectiveDate, today, agent, clock.instant(), reason.trim());
    }

    private static BusinessException notFound(Long id) {
        return new BusinessException(ErrorCode.NOT_FOUND, "Policy " + id + " does not exist.");
    }

    private void requireIssuable(Quote quote, LocalDate today) {
        switch (quote.statusOn(today)) {
            case ISSUED -> throw alreadyIssued();
            case EXPIRED -> throw new BusinessException(ErrorCode.QUOTE_EXPIRED,
                    "This quote has expired. Create a new quote.");
            case PENDING_REVIEW -> throw new BusinessException(ErrorCode.QUOTE_REVIEW_REQUIRED,
                    "This quote needs review before it can be issued: " + quote.getReviewReason() + ".");
            case REJECTED -> throw new BusinessException(ErrorCode.QUOTE_REJECTED,
                    "This quote was rejected in review.");
            case READY, APPROVED -> {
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
