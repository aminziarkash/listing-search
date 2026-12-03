package com.amin.listings.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ListingApiIntegrationTest {

    private static final String URL = "/api/v1/listings";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsRankedListingsForACity() throws Exception {
        ResultActions response = mockMvc.perform(get(URL)
                .param("city", "Springfield")
                .param("targetBudget", "450000"));

        response.andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(4))
                .andExpect(jsonPath("$.items[0].listing.id").value("A1"))
                .andExpect(jsonPath("$.items[0].listing.status").value("active"))
                .andExpect(jsonPath("$.items[0].score").isNumber());
    }

    @Test
    void usesDefaultPagination() throws Exception {
        ResultActions response = mockMvc.perform(get(URL));

        response.andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.pageSize").value(10))
                .andExpect(jsonPath("$.totalItems").value(11))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void returnsEmptyResultForUnknownCity() throws Exception {
        ResultActions response = mockMvc.perform(get(URL)
                .param("city", "Atlantis"));

        response.andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(0))
                .andExpect(jsonPath("$.items").isEmpty());
    }

    @Test
    void rejectsMinPriceAboveMaxPrice() throws Exception {
        ResultActions response = mockMvc.perform(get(URL)
                .param("minPrice", "500000")
                .param("maxPrice", "100000"));

        response.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid search"))
                .andExpect(jsonPath("$.errors",
                        hasItem("minPrice must not be greater than maxPrice")));
    }

    @Test
    void rejectsPageSizeOfZero() throws Exception {
        ResultActions response = mockMvc.perform(get(URL)
                .param("pageSize", "0"));

        response.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0]")
                        .value("pageSize must be greater than or equal to 1"));
    }

    @Test
    void rejectsTextAsPageNumber() throws Exception {
        ResultActions response = mockMvc.perform(get(URL)
                .param("page", "abc"));

        response.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasItem("page has an invalid value")));
    }
}