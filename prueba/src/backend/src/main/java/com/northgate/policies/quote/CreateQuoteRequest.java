package com.northgate.policies.quote;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.northgate.policies.rating.BusinessType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateQuoteRequest(
        @NotBlank(message = "is required") @Size(max = 120, message = "must have at most 120 characters")
        String businessName,
        @NotNull(message = "is required")
        BusinessType businessType,
        @NotNull(message = "is required")
        @DecimalMin(value = "10000", message = "must be between 10000 and 2000000")
        @DecimalMax(value = "2000000", message = "must be between 10000 and 2000000")
        @Digits(integer = 7, fraction = 2, message = "must have at most 2 decimals")
        BigDecimal insuredValue,
        @NotNull(message = "is required")
        LocalDate startDate) {
}
