package com.northgate.policies.policy;

import jakarta.validation.constraints.NotNull;

public record IssuePolicyRequest(@NotNull(message = "is required") Long quoteId) {
}
