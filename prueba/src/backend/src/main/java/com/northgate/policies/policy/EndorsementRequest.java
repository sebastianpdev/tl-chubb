package com.northgate.policies.policy;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.northgate.policies.shared.InsuredValue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EndorsementRequest(
        @InsuredValue BigDecimal insuredValue,
        @NotNull(message = "is required") LocalDate effectiveDate,
        @NotBlank(message = "is required") @Size(max = 500, message = "must have at most 500 characters")
        String reason) {
}
