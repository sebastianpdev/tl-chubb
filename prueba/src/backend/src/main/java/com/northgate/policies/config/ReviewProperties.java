package com.northgate.policies.config;

import java.math.BigDecimal;
import java.util.Set;

import com.northgate.policies.rating.BusinessType;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("review")
public record ReviewProperties(
        @NotNull BigDecimal maxInsuredValue,
        @NotNull Set<BusinessType> highRiskTypes,
        @NotNull BigDecimal highRiskMaxInsuredValue) {
}
