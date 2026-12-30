package com.northgate.policies.policy;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.northgate.policies.rating.BusinessType;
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
