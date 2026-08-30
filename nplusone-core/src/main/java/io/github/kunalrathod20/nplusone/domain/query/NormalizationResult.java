package io.github.kunalrathod20.nplusone.domain.query;

import java.util.Objects;

/**
 * Outcome of normalizing raw SQL into a structural shape suitable for fingerprinting.
 */
public record NormalizationResult(String normalizedSql, boolean success, String failureReason) {

    public NormalizationResult {
        if (success) {
            Objects.requireNonNull(normalizedSql, "normalizedSql");
            if (normalizedSql.isBlank()) {
                throw new IllegalArgumentException("normalizedSql must not be blank when success is true");
            }
            failureReason = null;
        } else {
            normalizedSql = null;
            Objects.requireNonNull(failureReason, "failureReason");
        }
    }

    public static NormalizationResult success(String normalizedSql) {
        return new NormalizationResult(normalizedSql, true, null);
    }

    public static NormalizationResult failure(String failureReason) {
        return new NormalizationResult(null, false, failureReason);
    }
}
