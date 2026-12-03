package com.amin.listings.model;

import java.math.BigDecimal;
import java.time.LocalDate;

// A record is immutable: constructor, getters, equals and hashCode come free
public record Listing(
        String id,
        String source,
        String address,
        String city,
        String state,
        String zip,                // text, because zips can start with 0
        BigDecimal price,          // exact decimals for money
        int bedrooms,
        double bathrooms,          // 1.5 is valid
        int sqft,
        double latitude,
        double longitude,
        LocalDate listedDate,      // a real date, so we can do date math
        ListingStatus status,
        String description
) {
    // id is only unique within one feed
    public String key() {
        return source + ":" + id;
    }
}
