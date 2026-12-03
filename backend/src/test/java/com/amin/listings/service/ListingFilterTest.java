package com.amin.listings.service;

import com.amin.listings.model.Listing;
import com.amin.listings.model.SearchCriteria;
import com.amin.listings.repository.JsonListingRepository;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ListingFilterTest {

    private final List<Listing> all =
            new JsonListingRepository(JsonMapper.builder().build()).findAll();
    private final ListingFilter filter = new ListingFilter();

    private List<String> ids(BigDecimal min, BigDecimal max, Integer beds, String city, String word) {
        var c = new SearchCriteria(min, max, beds, city, word, null, 1, 10);
        return all.stream().filter(l -> filter.matches(l, c)).map(Listing::id).toList();
    }

    @Test
    void showsOnlyActiveByDefault() {
        assertThat(ids(null, null, null, null, null)).hasSize(11).doesNotContain("A7");
    }

    @Test
    void priceBoundsAreInclusive() {
        assertThat(ids(new BigDecimal("450000"), new BigDecimal("470000"), null, null, null))
                .containsExactlyInAnyOrder("A1", "B7", "A5", "B11");
    }

    @Test
    void filtersByBedrooms() {
        assertThat(ids(null, null, 4, null, null)).containsExactly("A4");
    }

    @Test
    void cityIgnoresCaseAndSpaces() {
        assertThat(ids(null, null, null, "  springfield ", null))
                .containsExactlyInAnyOrder("A1", "B7", "A2", "B8");
    }

    @Test
    void unknownCityGivesNoResults() {
        assertThat(ids(null, null, null, "Atlantis", null)).isEmpty();
    }

    @Test
    void keywordIgnoresCase() {
        assertThat(ids(null, null, null, null, "METRO")).containsExactlyInAnyOrder("A5", "B11");
    }

    @Test
    void keywordDoesNotUnderstandNegation() {   // documents a known limitation
        assertThat(ids(null, null, null, null, "pets")).contains("A3");   // "no pets"
    }
}