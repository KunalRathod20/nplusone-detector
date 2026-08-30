package io.github.kunalrathod20.nplusone.domain;

/**
 * Non-negative count of queries or rows in the domain model.
 */
public record QueryCount(long value) {

    public QueryCount {
        if (value < 0) {
            throw new IllegalArgumentException("query count cannot be negative: " + value);
        }
    }

    public static QueryCount of(long value) {
        return new QueryCount(value);
    }

    public static QueryCount zero() {
        return new QueryCount(0);
    }

    public QueryCount plus(QueryCount other) {
        return new QueryCount(Math.addExact(this.value, other.value));
    }
}
