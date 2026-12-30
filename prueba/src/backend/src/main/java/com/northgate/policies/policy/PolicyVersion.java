package com.northgate.policies.policy;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
public class PolicyVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "policy_id")
    private Policy policy;

    private int versionNumber;
    private BigDecimal insuredValue;
    private BigDecimal annualPremium;
    private LocalDate effectiveDate;

    protected PolicyVersion() {
    }

    PolicyVersion(Policy policy, int versionNumber, BigDecimal insuredValue, BigDecimal annualPremium,
            LocalDate effectiveDate) {
        this.policy = policy;
        this.versionNumber = versionNumber;
        this.insuredValue = insuredValue;
        this.annualPremium = annualPremium;
        this.effectiveDate = effectiveDate;
    }

    public int getVersionNumber() {
        return versionNumber;
    }

    public BigDecimal getInsuredValue() {
        return insuredValue;
    }

    public BigDecimal getAnnualPremium() {
        return annualPremium;
    }

    public LocalDate getEffectiveDate() {
        return effectiveDate;
    }
}
