package com.amin.listings.service;

import com.amin.listings.model.Listing;
import com.amin.listings.model.SearchCriteria;
import com.amin.listings.model.SearchResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.amin.listings.service.TestListings.CLOCK;
import static com.amin.listings.service.TestListings.TODAY;
import static org.assertj.core.api.Assertions.assertThat;

class SearchServiceTest {

    private final List<Listing> data = List.of(
            TestListings.listing("C", 500_000, TODAY),
            TestListings.listing("A", 500_000, TODAY),
            TestListings.listing("B", 500_000, TODAY),
            TestListings.listing("D", 500_000, TODAY.minusDays(10)),
            TestListings.listing("E", 500_000, TODAY.minusDays(20)));

    // the repository has one method, so a lambda can stand in for it
    private final SearchService service =
            new SearchService(() -> data, new ListingFilter(), new RelevanceScorer(CLOCK));

    private SearchResult page(int page, String city) {
        return service.search(new SearchCriteria(null, null, null, city, null, null, page, 2));
    }

    private List<String> ids(SearchResult r) {
        return r.items().stream().map(s -> s.listing().id()).toList();
    }

    @Test
    void tiesAreBrokenByKey() {
        assertThat(ids(page(1, null))).containsExactly("A", "B");
        assertThat(ids(page(2, null))).containsExactly("C", "D");
    }

    @Test
    void lastPageCanBePartial() {
        assertThat(ids(page(3, null))).containsExactly("E");
        assertThat(page(3, null).totalPages()).isEqualTo(3);
    }

    @Test
    void pagePastTheEndIsEmpty() {
        assertThat(page(4, null).items()).isEmpty();
        assertThat(page(Integer.MAX_VALUE, null).items()).isEmpty();
    }

    @Test
    void noMatchesGivesZeroPages() {
        SearchResult r = page(1, "Atlantis");
        assertThat(r.totalItems()).isZero();
        assertThat(r.totalPages()).isZero();
    }
}