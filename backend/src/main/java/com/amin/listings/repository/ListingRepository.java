package com.amin.listings.repository;

import com.amin.listings.model.Listing;
import java.util.List;

// The rest of the app depends on this, not on JSON
public interface ListingRepository {
    List<Listing> findAll();
}