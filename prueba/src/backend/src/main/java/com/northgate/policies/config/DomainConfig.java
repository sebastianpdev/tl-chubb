package com.northgate.policies.config;

import java.time.Clock;
import java.time.ZoneId;

import com.northgate.policies.policy.ProrationCalculator;
import com.northgate.policies.quote.ReviewRule;
import com.northgate.policies.rating.RatingCalculator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Wires the plain Java rules into Spring. */
@Configuration
@EnableConfigurationProperties(ReviewProperties.class)
public class DomainConfig {

    @Bean
    Clock clock(@Value("${app.time-zone}") ZoneId zone) {
        return Clock.system(zone);
    }

    @Bean
    RatingCalculator ratingCalculator() {
        return new RatingCalculator();
    }

    @Bean
    ProrationCalculator prorationCalculator() {
        return new ProrationCalculator();
    }

    @Bean
    ReviewRule reviewRule(ReviewProperties properties) {
        return new ReviewRule(properties.maxInsuredValue(), properties.highRiskTypes(),
                properties.highRiskMaxInsuredValue());
    }
}
