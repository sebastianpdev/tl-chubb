package com.northgate.policies.policy;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.northgate.policies.rating.BusinessType;

public record PolicySummaryResponse(Long id, String policyNumber, String businessName, BusinessType businessType,
        PolicyStatus status, LocalDate startDate, LocalDate endDate, BigDecimal premiumInForce) {

    static PolicySummaryResponse of(Policy policy, LocalDate today) {
        return new PolicySummaryResponse(policy.getId(), policy.getPolicyNumber(), policy.getBusinessName(),
                policy.getBusinessType(), policy.statusOn(today), policy.getStartDate(), policy.getEndDate(),
                policy.premiumInForceOn(today));
    }
}
