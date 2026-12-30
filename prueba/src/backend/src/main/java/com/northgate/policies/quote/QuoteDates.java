package com.northgate.policies.quote;

import java.time.LocalDate;

/** R01 date rules. */
public final class QuoteDates {

    private static final int MAX_DAYS_AHEAD = 60;
    private static final int VALIDITY_DAYS = 30;

    private QuoteDates() {
    }

    public static boolean isStartDateAllowed(LocalDate startDate, LocalDate today) {
        return !startDate.isBefore(today) && !startDate.isAfter(today.plusDays(MAX_DAYS_AHEAD));
    }

    public static LocalDate validUntil(LocalDate createdOn) {
        return createdOn.plusDays(VALIDITY_DAYS);
    }

    /** Quotes created before this date have expired. */
    public static LocalDate oldestValidCreation(LocalDate today) {
        return today.minusDays(VALIDITY_DAYS);
    }

    public static boolean isExpired(LocalDate createdOn, LocalDate today) {
        return today.isAfter(validUntil(createdOn));
    }
}
