package com.northgate.policies;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:changes;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
@Import(FixedClock.class)
class EndorsementAndCancellationIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    FixedClock.AdjustableClock clock;

    long policyId;

    @BeforeEach
    void issuePolicy() throws Exception {
        clock.today = FixedClock.TODAY;
        long quoteId = id(send("/api/quotes", """
                {"businessName": "Corner Shop", "businessType": "RETAIL_SHOP",
                 "insuredValue": 250000, "startDate": "2027-01-15"}"""));
        policyId = id(send("/api/policies", "{\"quoteId\": %d}".formatted(quoteId)));
    }

    @Test
    void keepsTheFullHistory() throws Exception {
        endorse("400000", "2027-07-15").andExpect(status().isCreated())
                .andExpect(jsonPath("$.movements[1].amount").value(158.79));
        cancel("2027-10-15").andExpect(status().isOk());

        mvc.perform(get("/api/policies/" + policyId))
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.cancellationDate").value("2027-10-15"))
                .andExpect(jsonPath("$.versions.length()").value(2))
                .andExpect(jsonPath("$.versions[1].annualPremium").value(840.00))
                .andExpect(jsonPath("$.movements[0].amount").value(525.00))
                .andExpect(jsonPath("$.movements[1].amount").value(158.79))
                .andExpect(jsonPath("$.movements[2].amount").value(-211.73))
                .andExpect(jsonPath("$.movements[2].reason").value("Closed"));
    }

    @Test
    void reportsBrokenRulesAndInvalidInput() throws Exception {
        endorse("250000", "2027-02-01").andExpect(status().is(422))
                .andExpect(jsonPath("$.code").value("INSURED_VALUE_UNCHANGED"));
        endorse("5000", "2027-02-01").andExpect(status().is(400))
                .andExpect(jsonPath("$.errors[0].field").value("insuredValue"));
        cancel("2026-12-31").andExpect(status().is(422))
                .andExpect(jsonPath("$.code").value("EFFECTIVE_DATE_OUT_OF_RANGE"));
        send("/api/policies/" + policyId + "/cancellation", "{\"effectiveDate\": \"2027-02-01\"}")
                .andExpect(status().is(400))
                .andExpect(jsonPath("$.errors[0].field").value("reason"));
    }

    @Test
    void concurrentCancellationsRefundOnce() throws Exception {
        Callable<Integer> attempt = () -> cancel("2027-02-01").andReturn().getResponse().getStatus();
        var executor = Executors.newFixedThreadPool(2);
        try {
            var first = executor.submit(attempt);
            var second = executor.submit(attempt);

            assertThat(List.of(first.get(), second.get())).containsExactlyInAnyOrder(200, 409);
        } finally {
            executor.shutdown();
        }
        mvc.perform(get("/api/policies/" + policyId))
                .andExpect(jsonPath("$.movements.length()").value(2));
    }

    private ResultActions endorse(String insuredValue, String date) throws Exception {
        return send("/api/policies/" + policyId + "/endorsements",
                "{\"insuredValue\": %s, \"effectiveDate\": \"%s\", \"reason\": \"Equipment\"}"
                        .formatted(insuredValue, date));
    }

    private ResultActions cancel(String date) throws Exception {
        return send("/api/policies/" + policyId + "/cancellation",
                "{\"effectiveDate\": \"%s\", \"reason\": \"Closed\"}".formatted(date));
    }

    private ResultActions send(String path, String body) throws Exception {
        return mvc.perform(post(path).header("X-Agent-Name", "Ana")
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private long id(ResultActions result) throws Exception {
        String body = result.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }
}
