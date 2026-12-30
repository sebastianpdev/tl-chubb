package com.northgate.policies.policy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.northgate.policies.rating.BusinessType;
import com.northgate.policies.shared.BusinessException;
import com.northgate.policies.shared.ErrorCode;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Version;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Generated;

@Entity
public class Policy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Generated
    @Column(insertable = false, updatable = false)
    private String policyNumber;

    private Long quoteId;
    private String businessName;

    @Enumerated(EnumType.STRING)
    private BusinessType businessType;

    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate cancellationDate;

    @Version
    private long version;

    @OneToMany(mappedBy = "policy", cascade = CascadeType.PERSIST)
    @OrderBy("versionNumber")
    @BatchSize(size = 100) // one query for the versions of a whole search page
    private List<PolicyVersion> versions = new ArrayList<>();

    @OneToMany(mappedBy = "policy", cascade = CascadeType.PERSIST)
    @OrderBy("id")
    private List<PremiumMovement> movements = new ArrayList<>();

    protected Policy() {
    }

    /** A new policy starts with version 1 and the ISSUE movement. */
    static Policy issue(Long quoteId, String businessName, BusinessType businessType, BigDecimal insuredValue,
            BigDecimal annualPremium, Term term, String agent, Instant now, String reason) {
        Policy policy = new Policy();
        policy.quoteId = quoteId;
        policy.businessName = businessName;
        policy.businessType = businessType;
        policy.startDate = term.startDate();
        policy.endDate = term.endDate();
        policy.versions.add(new PolicyVersion(policy, 1, insuredValue, annualPremium, term.startDate()));
        policy.movements.add(new PremiumMovement(policy, MovementType.ISSUE, term.startDate(), annualPremium,
                agent, now, reason));
        return policy;
    }

    /** R03: a new version, plus the premium difference for the rest of the term. */
    public void endorse(BigDecimal insuredValue, BigDecimal annualPremium, PolicyChange change,
            ProrationCalculator proration) {
        requireChangeAllowed(change);
        PolicyVersion latest = latestVersion();
        if (latest.getInsuredValue().compareTo(insuredValue) == 0) {
            throw new BusinessException(ErrorCode.INSURED_VALUE_UNCHANGED,
                    "The new insured value is the same as the current one.");
        }
        BigDecimal amount = proration.prorate(annualPremium.subtract(latest.getAnnualPremium()), term(),
                change.effectiveDate());
        versions.add(new PolicyVersion(this, latest.getVersionNumber() + 1,
                insuredValue.setScale(2, RoundingMode.UNNECESSARY), annualPremium, change.effectiveDate()));
        record(MovementType.ENDORSEMENT, amount, change);
    }

    /** R04: refunds the premium in force for the rest of the term. */
    public void cancel(PolicyChange change, ProrationCalculator proration) {
        requireChangeAllowed(change);
        BigDecimal refund = proration.prorate(latestVersion().getAnnualPremium().negate(), term(),
                change.effectiveDate());
        cancellationDate = change.effectiveDate();
        record(MovementType.CANCELLATION, refund, change);
    }

    private void requireChangeAllowed(PolicyChange change) {
        if (statusOn(change.today()) != PolicyStatus.ACTIVE) {
            throw new BusinessException(ErrorCode.POLICY_NOT_ACTIVE,
                    "A cancelled or expired policy cannot be changed.");
        }
        LocalDate effective = change.effectiveDate();
        if (effective.isBefore(change.today()) || !term().contains(effective)) {
            throw new BusinessException(ErrorCode.EFFECTIVE_DATE_OUT_OF_RANGE,
                    "The effective date must be today or later and within the term.");
        }
        LocalDate latest = latestVersion().getEffectiveDate();
        if (effective.isBefore(latest)) {
            throw new BusinessException(ErrorCode.EFFECTIVE_DATE_BEFORE_LATEST_VERSION,
                    "The effective date cannot be earlier than the latest change, " + latest + ".");
        }
    }

    private void record(MovementType type, BigDecimal amount, PolicyChange change) {
        movements.add(new PremiumMovement(this, type, change.effectiveDate(), amount, change.agent(), change.at(),
                change.reason()));
    }

    private Term term() {
        return new Term(startDate);
    }

    private PolicyVersion latestVersion() {
        return versions.get(versions.size() - 1);
    }

    public PolicyStatus statusOn(LocalDate today) {
        if (cancellationDate != null) {
            return PolicyStatus.CANCELLED;
        }
        return today.isAfter(endDate) ? PolicyStatus.EXPIRED : PolicyStatus.ACTIVE;
    }

    /** Assumption A8: what the customer is covered for today, or on the start date if not yet started. */
    public BigDecimal premiumInForceOn(LocalDate today) {
        LocalDate date = today.isBefore(startDate) ? startDate : today;
        boolean cancelled = cancellationDate != null && !today.isBefore(cancellationDate);
        if (cancelled || date.isAfter(endDate)) {
            return new BigDecimal("0.00");
        }
        BigDecimal premium = versions.get(0).getAnnualPremium();
        for (PolicyVersion candidate : versions) {
            if (!candidate.getEffectiveDate().isAfter(date)) {
                premium = candidate.getAnnualPremium();
            }
        }
        return premium;
    }

    public Long getId() {
        return id;
    }

    public String getPolicyNumber() {
        return policyNumber;
    }

    public Long getQuoteId() {
        return quoteId;
    }

    public String getBusinessName() {
        return businessName;
    }

    public BusinessType getBusinessType() {
        return businessType;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public LocalDate getCancellationDate() {
        return cancellationDate;
    }

    public List<PolicyVersion> getVersions() {
        return Collections.unmodifiableList(versions);
    }

    public List<PremiumMovement> getMovements() {
        return Collections.unmodifiableList(movements);
    }
}
