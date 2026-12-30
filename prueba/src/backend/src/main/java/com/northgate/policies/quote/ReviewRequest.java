package com.northgate.policies.quote;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReviewRequest(
        @NotNull(message = "is required") ReviewDecision decision,
        @NotBlank(message = "is required") @Size(max = 500, message = "must have at most 500 characters")
        String reason) {
}
