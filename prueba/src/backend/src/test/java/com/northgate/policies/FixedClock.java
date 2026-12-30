package com.northgate.policies;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/** Lets integration tests choose what day it is. */
@TestConfiguration
class FixedClock {

    static final LocalDate TODAY = LocalDate.parse("2027-01-02");

    static class AdjustableClock extends Clock {
        LocalDate today = TODAY;

        @Override
        public Instant instant() {
            return today.atTime(10, 0).toInstant(ZoneOffset.UTC);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    }

    @Bean
    @Primary
    AdjustableClock testClock() {
        return new AdjustableClock();
    }
}
