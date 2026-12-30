package com.northgate.policies.policy;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import org.hibernate.annotations.Immutable;

/** Append-only: there is no way to change or delete a movement. */
@Entity
@Immutable
public class PremiumMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "policy_id")
    private Policy policy;

    @Enumerated(EnumType.STRING)
    private MovementType type;

    private LocalDate effectiveDate;
    private BigDecimal amount;
    private String recordedBy;
    private Instant recordedAt;
    private String reason;

    protected PremiumMovement() {
    }

    PremiumMovement(Policy policy, MovementType type, LocalDate effectiveDate, BigDecimal amount,
            String recordedBy, Instant recordedAt, String reason) {
        this.policy = policy;
        this.type = type;
        this.effectiveDate = effectiveDate;
        this.amount = amount;
        this.recordedBy = recordedBy;
        this.recordedAt = recordedAt;
        this.reason = reason;
    }

    public MovementType getType() {
        return type;
    }

    public LocalDate getEffectiveDate() {
        return effectiveDate;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getRecordedBy() {
        return recordedBy;
    }

    public Instant getRecordedAt() {
        return recordedAt;
    }

    public String getReason() {
        return reason;
    }
}
