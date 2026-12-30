package com.northgate.policies.policy;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import com.northgate.policies.rating.BusinessType;

public record PolicyDetailResponse(Long id, String policyNumber, String businessName, BusinessType businessType,
        PolicyStatus status, LocalDate startDate, LocalDate endDate, BigDecimal premiumInForce, Long quoteId,
        LocalDate cancellationDate, List<Version> versions, List<Movement> movements) {

    public record Version(int number, BigDecimal insuredValue, BigDecimal annualPremium, LocalDate effectiveDate) {
    }

    public record Movement(MovementType type, LocalDate effectiveDate, BigDecimal amount, String recordedBy,
            Instant recordedAt, String reason) {
    }

    static PolicyDetailResponse of(Policy policy, LocalDate today) {
        return new PolicyDetailResponse(policy.getId(), policy.getPolicyNumber(), policy.getBusinessName(),
                policy.getBusinessType(), policy.statusOn(today), policy.getStartDate(), policy.getEndDate(),
                policy.premiumInForceOn(today), policy.getQuoteId(), policy.getCancellationDate(),
                policy.getVersions().stream()
                        .map(v -> new Version(v.getVersionNumber(), v.getInsuredValue(), v.getAnnualPremium(),
                                v.getEffectiveDate()))
                        .toList(),
                policy.getMovements().stream()
                        .map(m -> new Movement(m.getType(), m.getEffectiveDate(), m.getAmount(), m.getRecordedBy(),
                                m.getRecordedAt(), m.getReason()))
                        .toList());
    }
}
