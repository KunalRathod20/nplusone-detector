package io.github.kunalrathod20.nplusone.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class QueryCountTest {

    @Test
    void allowsZero() {
        assertThat(QueryCount.zero().value()).isZero();
    }

    @Test
    void rejectsNegativeValue() {
        assertThatThrownBy(() -> QueryCount.of(-1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("negative");
    }

    @Test
    void plusCombinesCounts() {
        QueryCount total = QueryCount.of(1).plus(QueryCount.of(100));

        assertThat(total.value()).isEqualTo(101);
    }
}
