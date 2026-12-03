package com.amin.listings.service;

import com.amin.listings.model.Listing;
import com.amin.listings.model.ListingStatus;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

class TestListings {

    static final Clock CLOCK = Clock.fixed(Instant.parse("2026-09-30T12:00:00Z"), ZoneOffset.UTC);

    static final LocalDate TODAY = LocalDate.now(CLOCK);

    static Listing listing(String id, int price, LocalDate listed) {
        return new Listing(id, "MLS_A", "1 Test St", "Miami", "FL", "33133",
                BigDecimal.valueOf(price), 3, 2.0, 1500, 0, 0,
                listed, ListingStatus.ACTIVE, "test");
    }
}