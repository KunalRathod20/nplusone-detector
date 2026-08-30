package io.github.kunalrathod20.nplusone.domain.query;

/**
 * Normalizes raw SQL into a deterministic structural representation.
 * <p>
 * Implementations replace literal values with placeholders while preserving
 * operators, keywords, and other structural tokens.
 */
@FunctionalInterface
public interface SqlNormalizer {

    /**
     * Normalizes the supplied SQL.
     *
     * @param sql raw SQL as observed by an integration adapter
     * @return a successful result with normalized SQL, or a failure result when
     *         normalization cannot be performed safely
     */
    NormalizationResult normalize(String sql);
}
