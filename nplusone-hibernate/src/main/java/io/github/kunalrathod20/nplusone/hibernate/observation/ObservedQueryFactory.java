package io.github.kunalrathod20.nplusone.hibernate.observation;

import io.github.kunalrathod20.nplusone.domain.SourceLocation;
import io.github.kunalrathod20.nplusone.domain.execution.ExecutionContext;
import io.github.kunalrathod20.nplusone.domain.execution.ExecutionContextSource;
import io.github.kunalrathod20.nplusone.domain.query.QueryExecution;
import io.github.kunalrathod20.nplusone.domain.query.QueryFingerprinter;
import io.github.kunalrathod20.nplusone.domain.query.QueryFingerprint;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Builds core {@link QueryExecution} objects from raw Hibernate observations.
 */
public final class ObservedQueryFactory {

    private final ApplicationSourceLocationResolver sourceLocationResolver;
    private final ExecutionContextSource executionContextSource;
    private final QueryFingerprinter queryFingerprinter;

    public ObservedQueryFactory(
            ApplicationSourceLocationResolver sourceLocationResolver,
            ExecutionContextSource executionContextSource,
            QueryFingerprinter queryFingerprinter
    ) {
        this.sourceLocationResolver = Objects.requireNonNull(sourceLocationResolver, "sourceLocationResolver");
        this.executionContextSource = Objects.requireNonNull(executionContextSource, "executionContextSource");
        this.queryFingerprinter = Objects.requireNonNull(queryFingerprinter, "queryFingerprinter");
    }

    public ObservedQueryFactory(ExecutionContextSource executionContextSource) {
        this(new ApplicationSourceLocationResolver(), executionContextSource, new QueryFingerprinter());
    }

    public ObservedQueryFactory(ExecutionContextSource executionContextSource, QueryFingerprinter queryFingerprinter) {
        this(new ApplicationSourceLocationResolver(), executionContextSource, queryFingerprinter);
    }

    /**
     * Creates a {@link QueryExecution} from a SQL string observed by Hibernate.
     *
     * @param sql            raw SQL as emitted by Hibernate
     * @param observedAt     timestamp when the query was observed
     * @param stackTrace     stack trace captured at observation time; may be empty
     */
    public QueryExecution create(String sql, Instant observedAt, StackTraceElement[] stackTrace) {
        Objects.requireNonNull(sql, "sql");
        Objects.requireNonNull(observedAt, "observedAt");

        if (sql.isBlank()) {
            throw new IllegalArgumentException("sql must not be blank");
        }

        SourceLocation sourceLocation = sourceLocationResolver.resolve(stackTrace);
        ExecutionContext executionContext = executionContextSource.current().orElse(null);
        QueryFingerprint fingerprint = queryFingerprinter.fingerprint(sql).orElse(null);

        return QueryExecution.builder(UUID.randomUUID(), observedAt, sql)
                .sourceLocation(sourceLocation)
                .executionContext(executionContext)
                .fingerprint(fingerprint)
                .build();
    }

    /**
     * Convenience overload that captures the current thread stack trace.
     */
    public QueryExecution create(String sql, Instant observedAt) {
        return create(sql, observedAt, Thread.currentThread().getStackTrace());
    }
}
