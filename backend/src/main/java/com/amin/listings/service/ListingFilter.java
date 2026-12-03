package com.amin.listings.service;

import com.amin.listings.model.Listing;
import com.amin.listings.model.ListingStatus;
import com.amin.listings.model.SearchCriteria;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class ListingFilter {

    // Each line is one rule; a new filter is one more line and one method
    public boolean matches(Listing listing, SearchCriteria searchCriteria) {
        return listing.status() == ListingStatus.ACTIVE
                && (searchCriteria.minPrice() == null || listing.price().compareTo(searchCriteria.minPrice()) >= 0)
                && (searchCriteria.maxPrice() == null || listing.price().compareTo(searchCriteria.maxPrice()) <= 0)
                && (searchCriteria.minBedrooms() == null || listing.bedrooms() >= searchCriteria.minBedrooms())
                && (searchCriteria.city() == null || listing.city().strip().equalsIgnoreCase(searchCriteria.city()))
                && (searchCriteria.keyword() == null || contains(listing.description(), searchCriteria.keyword()));
    }

    private boolean contains(String text, String keyword) {
        // Locale.ROOT gives the same lowercase result on every machine
        return text != null
                && text.toLowerCase(Locale.ROOT).contains(keyword.toLowerCase(Locale.ROOT));
    }
}