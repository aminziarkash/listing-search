package com.amin.listings.api;

import com.amin.listings.model.SearchCriteria;
import com.amin.listings.model.SearchResult;
import com.amin.listings.service.SearchService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ListingController.class)
class ListingControllerTest {

    private static final String URL = "/api/v1/listings";
    private static final SearchResult EMPTY_RESULT = new SearchResult(List.of(), 1, 10, 0, 0);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SearchService searchService;

    @Test
    void passesQueryParametersToTheService() throws Exception {
        when(searchService.search(any())).thenReturn(EMPTY_RESULT);

        ResultActions response = mockMvc.perform(get(URL)
                .param("city", "Reston")
                .param("minBedrooms", "3")
                .param("page", "2"));

        response.andExpect(status().isOk());

        ArgumentCaptor<SearchCriteria> captor = ArgumentCaptor.forClass(SearchCriteria.class);
        verify(searchService).search(captor.capture());
        SearchCriteria criteria = captor.getValue();

        assertThat(criteria.city()).isEqualTo("Reston");
        assertThat(criteria.minBedrooms()).isEqualTo(3);
        assertThat(criteria.page()).isEqualTo(2);
        assertThat(criteria.pageSize()).isEqualTo(10);   // default
    }

    @Test
    void doesNotCallTheServiceWhenInputIsInvalid() throws Exception {
        ResultActions response = mockMvc.perform(get(URL)
                .param("pageSize", "0"));

        response.andExpect(status().isBadRequest());
        verifyNoInteractions(searchService);
    }
}