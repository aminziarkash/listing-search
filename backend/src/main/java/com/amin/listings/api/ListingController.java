package com.amin.listings.api;

import com.amin.listings.model.SearchCriteria;
import com.amin.listings.model.SearchResult;
import com.amin.listings.service.SearchService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/listings")
public class ListingController {

    private final SearchService searchService;

    public ListingController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping
    public SearchResult search(@Valid @ModelAttribute SearchCriteria criteria) {
        return searchService.search(criteria);
    }
}