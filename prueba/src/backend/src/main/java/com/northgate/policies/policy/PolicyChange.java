package com.northgate.policies.policy;

import java.time.Instant;
import java.time.LocalDate;

/** Who asks for an endorsement or cancellation, from when, and why. */
public record PolicyChange(LocalDate effectiveDate, LocalDate today, String agent, Instant at, String reason) {
}
