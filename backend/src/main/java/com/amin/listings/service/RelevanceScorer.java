package com.amin.listings.service;

import com.amin.listings.model.Listing;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
public class RelevanceScorer {

    static final double BUDGET_WEIGHT = 0.7;
    static final double RECENCY_WEIGHT = 0.3;
    static final double HALF_LIFE_DAYS = 30;
    static final double OVER_BUDGET_PENALTY = 2;

    private final Clock clock;   // injected, so tests can fix "today"

    public RelevanceScorer(Clock clock) {
        this.clock = clock;
    }

    public double score(Listing listing, BigDecimal target) {
        double recency = recency(listing.listedDate());
        double score = target == null
                ? recency
                : BUDGET_WEIGHT * budgetFit(listing.price(), target) + RECENCY_WEIGHT * recency;
        return Math.round(score * 10_000) / 10_000.0;   // 4 decimals
    }

    private double budgetFit(BigDecimal price, BigDecimal target) {
        double diff = (price.doubleValue() - target.doubleValue()) / target.doubleValue();
        double penalty = diff > 0 ? diff * OVER_BUDGET_PENALTY : -diff;
        return Math.max(0, 1 - penalty);
    }

    private double recency(LocalDate listed) {
        long age = Math.max(0, ChronoUnit.DAYS.between(listed, LocalDate.now(clock)));
        return Math.pow(0.5, age / HALF_LIFE_DAYS);
    }
}