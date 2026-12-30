package com.northgate.policies.policy;

import static java.time.temporal.ChronoUnit.DAYS;

import java.time.LocalDate;
import java.time.Month;

/** A 12-month policy term. Start and end dates are both covered. */
public record Term(LocalDate startDate) {

    public LocalDate endDate() {
        LocalDate anniversary = startDate.plusYears(1);
        // 29 February has no anniversary: plusYears already gives the 28th, which is the last day.
        boolean leapDayStart = startDate.getMonth() == Month.FEBRUARY && startDate.getDayOfMonth() == 29;
        return leapDayStart ? anniversary : anniversary.minusDays(1);
    }

    public long days() {
        return DAYS.between(startDate, endDate()) + 1;
    }

    public boolean contains(LocalDate date) {
        return !date.isBefore(startDate) && !date.isAfter(endDate());
    }

    public long remainingDays(LocalDate effectiveDate) {
        if (!contains(effectiveDate)) {
            throw new IllegalArgumentException("Date " + effectiveDate + " is outside the term");
        }
        return DAYS.between(effectiveDate, endDate()) + 1;
    }
}
