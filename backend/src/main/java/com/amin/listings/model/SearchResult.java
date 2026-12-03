package com.amin.listings.model;

import java.util.List;

public record SearchResult(
        List<ScoredListing> items,
        int page,
        int pageSize,
        int totalItems,
        int totalPages) {
}