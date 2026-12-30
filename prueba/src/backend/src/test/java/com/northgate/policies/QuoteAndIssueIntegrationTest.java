package com.northgate.policies;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:quote-and-issue;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
@Import(FixedClock.class)
class QuoteAndIssueIntegrationTest {

    private static final LocalDate TODAY = FixedClock.TODAY;

    @Autowired
    MockMvc mvc;

    @Autowired
    FixedClock.AdjustableClock clock;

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
