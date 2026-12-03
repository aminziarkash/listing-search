package com.amin.listings.repository;

import com.amin.listings.model.Listing;
import com.amin.listings.model.ListingStatus;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class JsonListingRepositoryTest {

    private final ListingRepository repository =
            new JsonListingRepository(JsonMapper.builder().build());

    @Test
    void loadsAllSampleListings() {
        assertThat(repository.findAll()).hasSize(12);
    }

    @Test
    void mapsDatesAndStatus() {
        Listing a7 = repository.findAll().stream()
                .filter(l -> l.key().equals("MLS_A:A7"))
                .findFirst()
                .orElseThrow();

        assertThat(a7.status()).isEqualTo(ListingStatus.PENDING);
        assertThat(a7.listedDate()).isEqualTo(LocalDate.of(2026, 7, 28));
    }

    @Test
    void keysAreUnique() {
        assertThat(repository.findAll()).extracting(Listing::key).doesNotHaveDuplicates();
    }
}