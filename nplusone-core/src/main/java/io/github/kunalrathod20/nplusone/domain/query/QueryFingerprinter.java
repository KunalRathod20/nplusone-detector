package io.github.kunalrathod20.nplusone.domain.query;

import io.github.kunalrathod20.nplusone.domain.query.normalization.DefaultSqlNormalizer;

import java.util.Objects;
import java.util.Optional;

/**
 * Derives deterministic {@link QueryFingerprint} values from raw SQL.
 */
public final class QueryFingerprinter {

    private final SqlNormalizer normalizer;

    public QueryFingerprinter() {
        this(new DefaultSqlNormalizer());
    }

    public QueryFingerprinter(SqlNormalizer normalizer) {
        this.normalizer = Objects.requireNonNull(normalizer, "normalizer");
    }

    /**
     * Fingerprints raw SQL without throwing when normalization fails.
     *
     * @return a fingerprint when normalization succeeds; otherwise {@link Optional#empty()}
     */
    public Optional<QueryFingerprint> fingerprint(String rawSql) {
        NormalizationResult result = normalizer.normalize(rawSql);
        if (!result.success()) {
            return Optional.empty();
        }
        return Optional.of(QueryFingerprint.of(result.normalizedSql()));
    }

    /**
     * Normalizes raw SQL without throwing when normalization fails.
     */
    public Optional<String> normalize(String rawSql) {
        NormalizationResult result = normalizer.normalize(rawSql);
        if (!result.success()) {
            return Optional.empty();
        }
        return Optional.of(result.normalizedSql());
    }
}
