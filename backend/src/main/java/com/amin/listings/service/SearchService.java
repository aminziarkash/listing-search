package com.amin.listings.service;

import com.amin.listings.model.ScoredListing;
import com.amin.listings.model.SearchCriteria;
import com.amin.listings.model.SearchResult;
import com.amin.listings.repository.ListingRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class SearchService {

    // best score, then newest, then key: the order is always the same
    private static final Comparator<ScoredListing> RANKING =
            Comparator.comparingDouble(ScoredListing::score).reversed()
                    .thenComparing(s -> s.listing().listedDate(), Comparator.reverseOrder())
                    .thenComparing(s -> s.listing().key());

    private final ListingRepository repository;
    private final ListingFilter filter;
    private final RelevanceScorer scorer;

    public SearchService(ListingRepository repository, ListingFilter filter, RelevanceScorer scorer) {
        this.repository = repository;
        this.filter = filter;
        this.scorer = scorer;
    }

    public SearchResult search(SearchCriteria c) {
        List<ScoredListing> ranked = repository.findAll().stream()
                .filter(l -> filter.matches(l, c))
                .map(l -> new ScoredListing(l, scorer.score(l, c.targetBudget())))
                .sorted(RANKING)
                .toList();

        int total = ranked.size();
        int totalPages = (total + c.pageSize() - 1) / c.pageSize();   // rounds up
        long skip = (long) (c.page() - 1) * c.pageSize();             // long avoids overflow
        List<ScoredListing> items = ranked.stream().skip(skip).limit(c.pageSize()).toList();

        return new SearchResult(items, c.page(), c.pageSize(), total, totalPages);
    }
}