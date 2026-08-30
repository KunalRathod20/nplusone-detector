package io.github.kunalrathod20.nplusone.domain.query;

import java.util.Objects;

/**
 * Structural identity of a database query, independent of individual parameter values.
 * <p>
 * The {@link #value()} is the normalized SQL representation. Two queries with the
 * same structural shape produce equal fingerprints.
 */
public record QueryFingerprint(String value) {

    public QueryFingerprint {
        Objects.requireNonNull(value, "value");
        if (value.isBlank()) {
            throw new IllegalArgumentException("fingerprint value must not be blank");
        }
    }

    public static QueryFingerprint of(String value) {
        return new QueryFingerprint(value);
    }

    /**
     * @return normalized SQL used as the deterministic fingerprint identity
     */
    public String normalizedSql() {
        return value;
    }
}
