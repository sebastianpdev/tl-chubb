package com.northgate.policies.quote;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface QuoteRepository extends JpaRepository<Quote, Long> {

    /**
     * Status is not stored, so this mirrors {@link Quote#statusOn}.
     * Quotes created before {@code oldestValid} have expired.
     */
    @Query("""
            select q from Quote q where :status is null
              or (:status = 'ISSUED' and q.policyId is not null)
              or (q.policyId is null and (
                   (:status = 'REJECTED' and q.reviewDecision = com.northgate.policies.quote.ReviewDecision.REJECT)
                or (:status = 'EXPIRED' and q.createdOn < :oldestValid and (q.reviewDecision is null
                      or q.reviewDecision <> com.northgate.policies.quote.ReviewDecision.REJECT))
                or (q.createdOn >= :oldestValid and (
                      (:status = 'APPROVED'
                          and q.reviewDecision = com.northgate.policies.quote.ReviewDecision.APPROVE)
                   or (:status = 'PENDING_REVIEW' and q.reviewReason is not null and q.reviewDecision is null)
                   or (:status = 'READY' and q.reviewReason is null)))))
            """)
    Page<Quote> search(String status, LocalDate oldestValid, Pageable pageable);
}
