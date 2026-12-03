package com.amin.listings.model;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class SearchCriteriaTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void rejectsMinPriceAboveMax() {
        var c = new SearchCriteria(BigDecimal.TEN, BigDecimal.ONE, null, null, null, null, 1, 10);
        assertThat(validator.validate(c))
                .extracting(v -> v.getMessage())
                .containsExactly("minPrice must not be greater than maxPrice");
    }

    @Test
    void reportsAllErrorsTogether() {
        var c = new SearchCriteria(null, null, -1, null, null, BigDecimal.ZERO, 0, 0);
        assertThat(validator.validate(c)).hasSize(4);
    }

    @Test
    void rejectsPageSizeAboveMaximum() {
        var c = new SearchCriteria(null, null, null, null, null, null, 1, 51);
        assertThat(validator.validate(c)).hasSize(1);
    }

    @Test
    void appliesDefaultsAndIgnoresBlankText() {
        var c = new SearchCriteria(null, null, null, " ", "", null, null, null);
        assertThat(c.city()).isNull();
        assertThat(c.keyword()).isNull();
        assertThat(c.page()).isEqualTo(1);
        assertThat(c.pageSize()).isEqualTo(10);
    }

    @Test
    void rejectsVeryLongKeyword() {
        String longKeyword = "a".repeat(101);

        var criteria = new SearchCriteria(null, null, null, null, longKeyword, null, 1, 10);

        assertThat(validator.validate(criteria)).hasSize(1);
    }
}