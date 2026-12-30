package com.northgate.policies;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:quote-and-issue;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
@Import(QuoteAndIssueIntegrationTest.FixedClock.class)
class QuoteAndIssueIntegrationTest {

    private static final LocalDate TODAY = LocalDate.parse("2027-01-02");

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

    @TestConfiguration
    static class FixedClock {
        @Bean
        @Primary
        AdjustableClock testClock() {
            return new AdjustableClock();
        }
    }

    @Autowired
    MockMvc mvc;

    @Autowired
    AdjustableClock clock;

    @BeforeEach
    void resetClock() {
        clock.today = TODAY;
    }

    @Test
    void createsAQuoteWithItsPremium() throws Exception {
        createQuote("RETAIL_SHOP", "250000", "2027-01-15")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.annualPremium").value(525.00))
                .andExpect(jsonPath("$.status").value("READY"))
                .andExpect(jsonPath("$.validUntil").value("2027-02-01"))
                .andExpect(jsonPath("$.createdBy").value("Ana Pérez"))
                .andExpect(jsonPath("$.quoteNumber").isNotEmpty());
    }

    @Test
    void issuesAPolicyWithTermVersionAndMovement() throws Exception {
        long quoteId = quoteId("RETAIL_SHOP", "250000", "2027-01-15");

        issue(quoteId)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.policyNumber").isNotEmpty())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.endDate").value("2028-01-14"))
                .andExpect(jsonPath("$.premiumInForce").value(525.00))
                .andExpect(jsonPath("$.versions[0].insuredValue").value(250000.00))
                .andExpect(jsonPath("$.movements[0].type").value("ISSUE"))
                .andExpect(jsonPath("$.movements[0].amount").value(525.00))
                .andExpect(jsonPath("$.movements[0].recordedBy").value("Ana Pérez"));
        mvc.perform(get("/api/quotes/" + quoteId))
                .andExpect(jsonPath("$.status").value("ISSUED"))
                .andExpect(jsonPath("$.policyId").isNumber());
    }

    @Test
    void refusesASecondIssue() throws Exception {
        long quoteId = quoteId("OFFICE", "100000", "2027-01-15");
        issue(quoteId).andExpect(status().isCreated());

        expectError(issue(quoteId), 409, "QUOTE_ALREADY_ISSUED");
    }

    @Test
    void concurrentIssuesCreateOnePolicy() throws Exception {
        long quoteId = quoteId("OFFICE", "100000", "2027-01-15");
        Callable<Integer> attempt = () -> issue(quoteId).andReturn().getResponse().getStatus();

        var executor = Executors.newFixedThreadPool(2);
        try {
            List<Integer> statuses = executor.invokeAll(List.of(attempt, attempt)).stream()
                    .map(future -> {
                        try {
                            return future.get();
                        } catch (Exception e) {
                            throw new IllegalStateException(e);
                        }
                    })
                    .toList();
            assertThat(statuses).containsExactlyInAnyOrder(201, 409);
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void refusesAnExpiredQuote() throws Exception {
        long quoteId = quoteId("OFFICE", "100000", "2027-03-01");
        clock.today = TODAY.plusDays(31);

        expectError(issue(quoteId), 409, "QUOTE_EXPIRED");
    }

    @Test
    void refusesAQuoteWhoseStartDatePassed() throws Exception {
        long quoteId = quoteId("OFFICE", "100000", "2027-01-02");
        clock.today = TODAY.plusDays(1);

        expectError(issue(quoteId), 409, "START_DATE_PASSED");
    }

    @Test
    void refusesAQuotePendingReview() throws Exception {
        long quoteId = quoteId("RESTAURANT", "600000", "2027-01-15");

        expectError(issue(quoteId), 409, "QUOTE_REVIEW_REQUIRED");
    }

    @Test
    void reportsFieldErrors() throws Exception {
        expectError(createQuote("OFFICE", "9999.99", "2027-01-15"), 400, "VALIDATION_FAILED")
                .andExpect(jsonPath("$.errors[0].field").value("insuredValue"));
    }

    @Test
    void reportsUnreadableInput() throws Exception {
        expectError(createQuote("CASTLE", "100000", "2027-01-15"), 400, "VALIDATION_FAILED");
    }

    @Test
    void refusesAStartDateOutsideTheWindow() throws Exception {
        expectError(createQuote("OFFICE", "100000", "2027-03-04"), 422, "START_DATE_OUT_OF_RANGE");
    }

    @Test
    void requiresAnAgentName() throws Exception {
        expectError(mvc.perform(post("/api/policies").contentType(MediaType.APPLICATION_JSON)
                .content("{\"quoteId\": 1}")), 400, "AGENT_NAME_REQUIRED");
    }

    @Test
    void reportsUnknownRecordsAndPaths() throws Exception {
        expectError(mvc.perform(get("/api/policies/999999")), 404, "NOT_FOUND");
        expectError(mvc.perform(get("/api/nothing")), 404, "NOT_FOUND");
    }

    private ResultActions createQuote(String type, String insuredValue, String startDate) throws Exception {
        return mvc.perform(post("/api/quotes")
                .header("X-Agent-Name", "Ana%20P%C3%A9rez")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"businessName": "Cafe Sol", "businessType": "%s", "insuredValue": %s, "startDate": "%s"}
                        """.formatted(type, insuredValue, startDate)));
    }

    private long quoteId(String type, String insuredValue, String startDate) throws Exception {
        String body = createQuote(type, insuredValue, startDate).andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private ResultActions issue(long quoteId) throws Exception {
        return mvc.perform(post("/api/policies")
                .header("X-Agent-Name", "Ana%20P%C3%A9rez")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"quoteId\": %d}".formatted(quoteId)));
    }

    private ResultActions expectError(ResultActions result, int httpStatus, String code) throws Exception {
        return result.andExpect(status().is(httpStatus))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value(code))
                .andExpect(jsonPath("$.errors").isArray());
    }
}
