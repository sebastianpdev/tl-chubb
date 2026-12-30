package com.northgate.policies.quote;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.northgate.policies.rating.BusinessType;
import com.northgate.policies.shared.InsuredValue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateQuoteRequest(
        @NotBlank(message = "is required") @Size(max = 120, message = "must have at most 120 characters")
        String businessName,
        @NotNull(message = "is required")
        BusinessType businessType,
        @InsuredValue
        BigDecimal insuredValue,
        @NotNull(message = "is required")
        LocalDate startDate) {
}
