package com.amin.listings.service;

import com.amin.listings.model.Listing;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static com.amin.listings.service.TestListings.CLOCK;
import static com.amin.listings.service.TestListings.TODAY;
import static com.amin.listings.service.TestListings.listing;
import static org.assertj.core.api.Assertions.assertThat;

class RelevanceScorerTest {

    private static final BigDecimal TARGET = BigDecimal.valueOf(500_000);
    private static final BigDecimal NO_TARGET = null;

    private final RelevanceScorer scorer = new RelevanceScorer(CLOCK);

    @Test
    void perfectMatchListedTodayScoresOne() {
        Listing home = listing("1", 500_000, TODAY);

        double score = scorer.score(home, TARGET);

        assertThat(score).isEqualTo(1.0);
    }

    @Test
    void recencyHalvesAfterThirtyDays() {
        LocalDate thirtyDaysAgo = TODAY.minusDays(30);
        Listing home = listing("1", 500_000, thirtyDaysAgo);

        double score = scorer.score(home, NO_TARGET);

        assertThat(score).isEqualTo(0.5);
    }

    @Test
    void overBudgetIsPenalizedMoreThanUnderBudget() {
        Listing tenPercentUnder = listing("1", 450_000, TODAY);
        Listing tenPercentOver = listing("2", 550_000, TODAY);

        double underScore = scorer.score(tenPercentUnder, TARGET);
        double overScore = scorer.score(tenPercentOver, TARGET);

        assertThat(underScore).isEqualTo(0.93);   // 0.7 * 0.9 + 0.3
        assertThat(overScore).isEqualTo(0.86);    // 0.7 * 0.8 + 0.3
    }

    @Test
    void budgetFitNeverGoesBelowZero() {
        Listing farOverBudget = listing("1", 2_000_000, TODAY);

        double score = scorer.score(farOverBudget, TARGET);

        assertThat(score).isEqualTo(0.3);         // only recency is left
    }

    @Test
    void futureDateCountsAsToday() {
        LocalDate inFiveDays = TODAY.plusDays(5);
        Listing home = listing("1", 500_000, inFiveDays);

        double score = scorer.score(home, NO_TARGET);

        assertThat(score).isEqualTo(1.0);
    }
}