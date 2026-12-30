package com.northgate.policies.quote;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;

import com.northgate.policies.rating.BusinessType;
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
        if (QuoteDates.isExpired(createdOn, today)) {
            return QuoteStatus.EXPIRED;
        }
        return reviewReason == null ? QuoteStatus.READY : QuoteStatus.PENDING_REVIEW;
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

    public Long getPolicyId() {
        return policyId;
    }
}
