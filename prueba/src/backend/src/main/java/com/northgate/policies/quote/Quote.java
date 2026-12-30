package com.northgate.policies.quote;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;

import com.northgate.policies.rating.BusinessType;
import com.northgate.policies.shared.BusinessException;
import com.northgate.policies.shared.ErrorCode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Version;
import org.hibernate.annotations.Generated;

@Entity
public class Quote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Generated
    @Column(insertable = false, updatable = false)
    private String quoteNumber;

    private String businessName;

    @Enumerated(EnumType.STRING)
    private BusinessType businessType;

    private BigDecimal insuredValue;
    private LocalDate startDate;
    private BigDecimal annualPremium;
    private String reviewReason;
    private String createdBy;
    private LocalDate createdOn;
    private Instant createdAt;
    private Long policyId;

    @Enumerated(EnumType.STRING)
    private ReviewDecision reviewDecision;

    private String reviewComment;
    private String reviewedBy;
    private Instant reviewedAt;

    @Version
    private long version;

    protected Quote() {
    }

    Quote(String businessName, BusinessType businessType, BigDecimal insuredValue, LocalDate startDate,
            BigDecimal annualPremium, String reviewReason, String createdBy, LocalDate createdOn,
            Instant createdAt) {
        this.businessName = businessName;
        this.businessType = businessType;
        this.insuredValue = insuredValue.setScale(2, RoundingMode.UNNECESSARY);
        this.startDate = startDate;
        this.annualPremium = annualPremium;
        this.reviewReason = reviewReason;
        this.createdBy = createdBy;
        this.createdOn = createdOn;
        this.createdAt = createdAt;
    }

    public QuoteStatus statusOn(LocalDate today) {
        if (policyId != null) {
            return QuoteStatus.ISSUED;
        }
        if (reviewDecision == ReviewDecision.REJECT) {
            return QuoteStatus.REJECTED;
        }
        if (QuoteDates.isExpired(createdOn, today)) {
            return QuoteStatus.EXPIRED;
        }
        if (reviewDecision == ReviewDecision.APPROVE) {
            return QuoteStatus.APPROVED;
        }
        return reviewReason == null ? QuoteStatus.READY : QuoteStatus.PENDING_REVIEW;
    }

    /** R07: a different agent approves or rejects, once. */
    public void review(ReviewDecision decision, String comment, String reviewer, Instant now, LocalDate today) {
        QuoteStatus status = statusOn(today);
        if (status == QuoteStatus.EXPIRED) {
            throw new BusinessException(ErrorCode.QUOTE_EXPIRED, "This quote has expired. Create a new quote.");
        }
        if (status != QuoteStatus.PENDING_REVIEW) {
            throw new BusinessException(ErrorCode.QUOTE_NOT_PENDING_REVIEW,
                    "This quote is not waiting for review.");
        }
        if (createdBy.equalsIgnoreCase(reviewer)) {
            throw new BusinessException(ErrorCode.REVIEWER_IS_CREATOR,
                    "A different agent must review this quote.");
        }
        reviewDecision = decision;
        reviewComment = comment;
        reviewedBy = reviewer;
        reviewedAt = now;
    }

    public void markIssued(Long policyId) {
        this.policyId = policyId;
    }

    public Long getId() {
        return id;
    }

    public String getQuoteNumber() {
        return quoteNumber;
    }

    public String getBusinessName() {
        return businessName;
    }

    public BusinessType getBusinessType() {
        return businessType;
    }

    public BigDecimal getInsuredValue() {
        return insuredValue;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public BigDecimal getAnnualPremium() {
        return annualPremium;
    }

    public String getReviewReason() {
        return reviewReason;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public LocalDate getCreatedOn() {
        return createdOn;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public ReviewDecision getReviewDecision() {
        return reviewDecision;
    }

    public String getReviewComment() {
        return reviewComment;
    }

    public String getReviewedBy() {
        return reviewedBy;
    }

    public Instant getReviewedAt() {
        return reviewedAt;
    }

    public Long getPolicyId() {
        return policyId;
    }
}
