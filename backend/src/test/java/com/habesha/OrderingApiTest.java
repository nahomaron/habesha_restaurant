package com.habesha;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Runs against a real PostgreSQL with the demo data. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class OrderingApiTest {
    static final String A = "/v1/branches/00000000-0000-0000-0001-000000000001";
    static final String B = "/v1/branches/00000000-0000-0000-0001-000000000002";
    static final String DORO = "00000000-0000-0000-0003-000000000001";
    static final String HOT = "00000000-0000-0000-0005-000000000002";

    @Autowired
    MockMvc mvc;

    ResultActions quote(String branch, String body) throws Exception {
        return mvc.perform(post(branch + "/quotes").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    static String doro(int quantity) {
        return """
                {"fulfilment":"PICKUP","lines":[{"itemId":"%s","quantity":%d,"optionIds":["%s"]}]}
                """.formatted(DORO, quantity, HOT);
    }

    @Test
    void listsBranches() throws Exception {
        mvc.perform(get("/v1/branches")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].currency").value("ZAR"));
    }

    @Test
    void menuAppliesBranchPriceAvailabilityAndFastingFilter() throws Exception {
        mvc.perform(get(B + "/menu")).andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].priceMinor").value(17000))
                .andExpect(jsonPath("$.items[0].optionGroups.length()").value(2))
                .andExpect(jsonPath("$.items[1].available").value(false));
        mvc.perform(get(A + "/menu").param("fastingOnly", "true"))
                .andExpect(jsonPath("$.items.length()").value(2));
    }

    @Test
    void quotesUseTheBranchPrice() throws Exception {
        quote(A, doro(2)).andExpect(status().isOk()).andExpect(jsonPath("$.totalMinor").value(32000));
        quote(B, doro(2)).andExpect(status().isOk()).andExpect(jsonPath("$.totalMinor").value(34000));
    }

    @Test
    void reportsErrors() throws Exception {
        quote(A, """
                {"fulfilment":"PICKUP","lines":[{"itemId":"%s","quantity":1}]}
                """.formatted(DORO)).andExpect(status().is(422))
                .andExpect(jsonPath("$.code").value("INVALID_OPTION_SELECTION"));
        quote(A, doro(0)).andExpect(status().isBadRequest());
        mvc.perform(get("/v1/branches/00000000-0000-0000-0000-000000000099/menu")).andExpect(status().isNotFound());
    }
}
