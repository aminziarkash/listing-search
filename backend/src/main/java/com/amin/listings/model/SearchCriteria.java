package com.amin.listings.model;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record SearchCriteria(

        @PositiveOrZero
        BigDecimal minPrice,
        @PositiveOrZero
        BigDecimal maxPrice,
        @PositiveOrZero
        Integer minBedrooms,
        @Size(max = 100)
        String city,
        @Size(max = 100)
        String keyword,
        @Positive
        BigDecimal targetBudget,
        @Min(1)
        Integer page,
        @Min(1) @Max(50)
        Integer pageSize) {

    public SearchCriteria {
        city = blankToNull(city);
        keyword = blankToNull(keyword);
        page = page == null ? 1 : page;              // defaults
        pageSize = pageSize == null ? 10 : pageSize;
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.strip();
    }

    @AssertTrue(message = "minPrice must not be greater than maxPrice")
    public boolean isPriceRangeValid() {
        return minPrice == null || maxPrice == null || minPrice.compareTo(maxPrice) <= 0;
    }
}