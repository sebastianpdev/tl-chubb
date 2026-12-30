package com.northgate.policies;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Each test starts from an empty database, so counts are exact. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:review-and-search")
@AutoConfigureMockMvc
@Import(FixedClock.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ReviewAndSearchIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    FixedClock.AdjustableClock clock;

    @BeforeEach
    void resetClock() {
        clock.today = FixedClock.TODAY;
    }

    @Test
    void reviewedQuoteCanBeIssued() throws Exception {
        long id = quote("Cafe Sol", "RESTAURANT", 600000);
        review(id, "Ana", "APPROVE").andExpect(status().is(422))
                .andExpect(jsonPath("$.code").value("REVIEWER_IS_CREATOR"));

        review(id, "Luis", "APPROVE").andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.review.reviewedBy").value("Luis"))
                .andExpect(jsonPath("$.review.reason").value("Because"));

        issue(id).andExpect(status().isCreated());
    }

    @Test
    void rejectedQuoteCannotBeIssued() throws Exception {
        long id = quote("Cafe Sol", "RESTAURANT", 600000);
        review(id, "Luis", "REJECT").andExpect(status().isOk());

        issue(id).andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("QUOTE_REJECTED"));
    }

    @Test
    void listsQuotesByTheirCurrentStatus() throws Exception {
        long ready = quote("Ready", "OFFICE", 100000);
        long pending = quote("Pending", "WORKSHOP", 600000);
        long rejected = quote("Rejected", "WORKSHOP", 600000);
        review(rejected, "Luis", "REJECT").andExpect(status().isOk());

        listQuotes("PENDING_REVIEW").andExpect(jsonPath("$.totalItems").value(1))
                .andExpect(jsonPath("$.items[0].id").value(pending));
        listQuotes("READY").andExpect(jsonPath("$.items[0].id").value(ready));
        listQuotes("REJECTED").andExpect(jsonPath("$.items[0].id").value(rejected));

        clock.today = FixedClock.TODAY.plusDays(31);
        listQuotes("PENDING_REVIEW").andExpect(jsonPath("$.totalItems").value(0));
        listQuotes("EXPIRED").andExpect(jsonPath("$.totalItems").value(2));
    }

    @Test
    void searchesPaginatesAndFilters() throws Exception {
        List<Long> policies = new ArrayList<>();
        for (int i = 1; i <= 25; i++) {
            policies.add(policy("Bakery " + i));
        }
        policy("100% Books");
        send("/api/policies/" + policies.get(0) + "/cancellation", "Ana",
                "{\"effectiveDate\": \"2027-02-01\", \"reason\": \"Closed\"}").andExpect(status().isOk());

        search("q=BAKERY").andExpect(jsonPath("$.totalItems").value(25))
                .andExpect(jsonPath("$.items.length()").value(20))
                .andExpect(jsonPath("$.items[0].businessName").value("Bakery 25"));
        search("q=bakery&page=1").andExpect(jsonPath("$.items.length()").value(5));
        search("q=pol-000003").andExpect(jsonPath("$.totalItems").value(1));
        search("q={q}", "%").andExpect(jsonPath("$.totalItems").value(1)); // % is not a wildcard
        search("status=CANCELLED").andExpect(jsonPath("$.totalItems").value(1))
                .andExpect(jsonPath("$.items[0].premiumInForce").value(150.00));
        search("status=ACTIVE").andExpect(jsonPath("$.totalItems").value(25));
        search("status=EXPIRED").andExpect(jsonPath("$.totalItems").value(0));

        clock.today = FixedClock.TODAY.plusYears(2);
        search("status=EXPIRED").andExpect(jsonPath("$.totalItems").value(25));
    }

    @Test
    void refusesBadPageParameters() throws Exception {
        for (String query : List.of("size=101", "size=0", "page=-1", "status=NOPE", "page=abc")) {
            search(query).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
        }
    }

    private ResultActions search(String query, Object... variables) throws Exception {
        return mvc.perform(get("/api/policies?" + query, variables));
    }

    private ResultActions listQuotes(String status) throws Exception {
        return mvc.perform(get("/api/quotes?status=" + status));
    }

    private long quote(String name, String type, int insuredValue) throws Exception {
        return id(send("/api/quotes", "Ana", """
                {"businessName": "%s", "businessType": "%s", "insuredValue": %d, "startDate": "2027-01-15"}"""
                .formatted(name, type, insuredValue)));
    }

    private long policy(String name) throws Exception {
        return id(issue(quote(name, "OFFICE", 100000)));
    }

    private ResultActions issue(long quoteId) throws Exception {
        return send("/api/policies", "Ana", "{\"quoteId\": %d}".formatted(quoteId));
    }

    private ResultActions review(long quoteId, String agent, String decision) throws Exception {
        return send("/api/quotes/" + quoteId + "/review", agent,
                "{\"decision\": \"%s\", \"reason\": \"Because\"}".formatted(decision));
    }

    private ResultActions send(String path, String agent, String body) throws Exception {
        return mvc.perform(post(path).header("X-Agent-Name", agent)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private long id(ResultActions result) throws Exception {
        String body = result.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }
}
