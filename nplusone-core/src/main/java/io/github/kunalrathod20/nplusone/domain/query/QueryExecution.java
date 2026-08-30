package io.github.kunalrathod20.nplusone.domain.query;

import io.github.kunalrathod20.nplusone.domain.ExecutionDuration;
import io.github.kunalrathod20.nplusone.domain.SourceLocation;
import io.github.kunalrathod20.nplusone.domain.execution.ExecutionContext;
import io.github.kunalrathod20.nplusone.domain.execution.OperationId;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * A single observed database query execution.
 * <p>
 * Identity is defined by {@link #executionId()}, not by SQL text. Two executions
 * with the same fingerprint remain distinct events.
 */
public final class QueryExecution {

    private final UUID executionId;
    private final Instant executedAt;
    private final String sql;
    private final QueryFingerprint fingerprint;
    private final ExecutionDuration duration;
    private final SourceLocation sourceLocation;
    private final ExecutionContext executionContext;
    private final List<String> parameters;

    private QueryExecution(
            UUID executionId,
            Instant executedAt,
            String sql,
            QueryFingerprint fingerprint,
            ExecutionDuration duration,
            SourceLocation sourceLocation,
            ExecutionContext executionContext,
            List<String> parameters
    ) {
        this.executionId = Objects.requireNonNull(executionId, "executionId");
        this.executedAt = Objects.requireNonNull(executedAt, "executedAt");
        this.sql = requireNonBlank(sql, "sql");
        this.fingerprint = fingerprint;
        this.duration = duration;
        this.sourceLocation = sourceLocation != null ? sourceLocation : SourceLocation.unknown();
        this.executionContext = executionContext;
        this.parameters = List.copyOf(parameters);
    }

    /**
     * Creates a query execution with the minimum information required by the domain.
     */
    public static QueryExecution of(UUID executionId, Instant executedAt, String sql) {
        return new QueryExecution(executionId, executedAt, sql, null, null, null, null, List.of());
    }

    public static Builder builder(UUID executionId, Instant executedAt, String sql) {
        return new Builder(executionId, executedAt, sql);
    }

    public UUID executionId() {
        return executionId;
    }

    public Instant executedAt() {
        return executedAt;
    }

    /**
     * @return raw SQL as observed by an integration adapter
     */
    public String sql() {
        return sql;
    }

    /**
     * @return structural fingerprint when known; {@code null} when not yet assigned
     */
    public QueryFingerprint fingerprint() {
        return fingerprint;
    }

    /**
     * @return elapsed time when measured; {@code null} when unavailable
     */
    public ExecutionDuration duration() {
        return duration;
    }

    public SourceLocation sourceLocation() {
        return sourceLocation;
    }

    /**
     * @return logical operation context when the query was observed inside an active scope;
     *         {@code null} when unscoped
     */
    public ExecutionContext executionContext() {
        return executionContext;
    }

    /**
     * @return operation id when scoped; {@code null} when the query is unscoped
     */
    public OperationId operationId() {
        return executionContext != null ? executionContext.operationId() : null;
    }

    /**
     * @return {@code true} when this query is associated with a logical operation
     */
    public boolean isScoped() {
        return executionContext != null;
    }

    /**
     * @return bound parameter values in observation order; never {@code null}
     */
    public List<String> parameters() {
        return parameters;
    }

    public boolean hasFingerprint() {
        return fingerprint != null;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof QueryExecution that)) {
            return false;
        }
        return executionId.equals(that.executionId);
    }

    @Override
    public int hashCode() {
        return executionId.hashCode();
    }

    @Override
    public String toString() {
        return "QueryExecution{id=" + executionId + ", sql=" + sql + "}";
    }

    private static String requireNonBlank(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName);
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }

    public static final class Builder {

        private final UUID executionId;
        private final Instant executedAt;
        private final String sql;
        private QueryFingerprint fingerprint;
        private ExecutionDuration duration;
        private SourceLocation sourceLocation;
        private ExecutionContext executionContext;
        private List<String> parameters = List.of();

        private Builder(UUID executionId, Instant executedAt, String sql) {
            this.executionId = executionId;
            this.executedAt = executedAt;
            this.sql = sql;
        }

        public Builder fingerprint(QueryFingerprint fingerprint) {
            this.fingerprint = fingerprint;
            return this;
        }

        public Builder duration(ExecutionDuration duration) {
            this.duration = duration;
            return this;
        }

        public Builder sourceLocation(SourceLocation sourceLocation) {
            this.sourceLocation = sourceLocation;
            return this;
        }

        public Builder executionContext(ExecutionContext executionContext) {
            this.executionContext = executionContext;
            return this;
        }

        public Builder parameters(List<String> parameters) {
            this.parameters = parameters;
            return this;
        }

        public QueryExecution build() {
            return new QueryExecution(
                    executionId,
                    executedAt,
                    sql,
                    fingerprint,
                    duration,
                    sourceLocation,
                    executionContext,
                    parameters
            );
        }
    }
}
