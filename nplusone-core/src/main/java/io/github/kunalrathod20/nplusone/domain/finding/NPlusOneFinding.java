package io.github.kunalrathod20.nplusone.domain.finding;

import io.github.kunalrathod20.nplusone.domain.QueryCount;
import io.github.kunalrathod20.nplusone.domain.SourceLocation;
import io.github.kunalrathod20.nplusone.domain.execution.ExecutionContext;
import io.github.kunalrathod20.nplusone.domain.execution.OperationId;
import io.github.kunalrathod20.nplusone.domain.query.QueryExecution;
import io.github.kunalrathod20.nplusone.domain.query.QueryFingerprint;

import java.util.Objects;
import java.util.UUID;

/**
 * Evidence that an observed query pattern may represent an N+1 problem.
 * <p>
 * A finding is a <em>candidate</em> interpretation of observed query activity.
 * It does not prove an ORM association, exact parent/child relationship, or
 * measured database row counts. Future analysis produces findings; this type
 * captures the result in a framework-independent form.
 */
public final class NPlusOneFinding {

    private final UUID findingId;
    private final QueryFingerprint parentFingerprint;
    private final QueryFingerprint repeatedFingerprint;
    private final QueryCount parentScopeCount;
    private final QueryCount repeatedExecutionCount;
    private final SourceLocation sourceLocation;
    private final ExecutionContext executionContext;
    private final QueryExecution representativeExecution;
    private final Confidence confidence;
    private final Severity severity;

    public NPlusOneFinding(
            UUID findingId,
            QueryFingerprint parentFingerprint,
            QueryFingerprint repeatedFingerprint,
            QueryCount parentScopeCount,
            QueryCount repeatedExecutionCount,
            SourceLocation sourceLocation,
            ExecutionContext executionContext,
            QueryExecution representativeExecution,
            Confidence confidence,
            Severity severity
    ) {
        this.findingId = Objects.requireNonNull(findingId, "findingId");
        this.parentFingerprint = Objects.requireNonNull(parentFingerprint, "parentFingerprint");
        this.repeatedFingerprint = Objects.requireNonNull(repeatedFingerprint, "repeatedFingerprint");
        if (parentFingerprint.equals(repeatedFingerprint)) {
            throw new IllegalArgumentException("parent and repeated fingerprints must differ");
        }
        this.parentScopeCount = requirePositive(parentScopeCount, "parentScopeCount");
        this.repeatedExecutionCount = requireAtLeast(repeatedExecutionCount, 2, "repeatedExecutionCount");
        this.sourceLocation = sourceLocation != null ? sourceLocation : SourceLocation.unknown();
        this.executionContext = executionContext;
        this.representativeExecution = representativeExecution;
        this.confidence = Objects.requireNonNull(confidence, "confidence");
        this.severity = Objects.requireNonNull(severity, "severity");
    }

    public static Builder builder(UUID findingId) {
        return new Builder(findingId);
    }

    public UUID findingId() {
        return findingId;
    }

    /**
     * @return fingerprint of the query interpreted as the parent/load query
     */
    public QueryFingerprint parentFingerprint() {
        return parentFingerprint;
    }

    /**
     * @return fingerprint of the query pattern repeated during the operation
     */
    public QueryFingerprint repeatedFingerprint() {
        return repeatedFingerprint;
    }

    /**
     * @return analysis-derived estimate of the parent scope size; not a measured row count
     */
    public QueryCount parentScopeCount() {
        return parentScopeCount;
    }

    public QueryCount repeatedExecutionCount() {
        return repeatedExecutionCount;
    }

    public SourceLocation sourceLocation() {
        return sourceLocation;
    }

    public ExecutionContext executionContext() {
        return executionContext;
    }

    /**
     * @return operation identifier when the finding is scoped; {@code null} when unscoped
     */
    public OperationId operationId() {
        return executionContext != null ? executionContext.operationId() : null;
    }

    /**
     * @return one observed execution that exemplifies the repeated pattern; may be {@code null}
     */
    public QueryExecution representativeExecution() {
        return representativeExecution;
    }

    public Confidence confidence() {
        return confidence;
    }

    public Severity severity() {
        return severity;
    }

    /**
     * @return total query executions implied by this finding (one parent + repeated child queries)
     */
    public QueryCount totalQueryCount() {
        return QueryCount.of(1).plus(repeatedExecutionCount);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof NPlusOneFinding that)) {
            return false;
        }
        return findingId.equals(that.findingId);
    }

    @Override
    public int hashCode() {
        return findingId.hashCode();
    }

    private static QueryCount requirePositive(QueryCount count, String fieldName) {
        Objects.requireNonNull(count, fieldName);
        if (count.value() < 1) {
            throw new IllegalArgumentException(fieldName + " must be at least 1");
        }
        return count;
    }

    private static QueryCount requireAtLeast(QueryCount count, long minimum, String fieldName) {
        Objects.requireNonNull(count, fieldName);
        if (count.value() < minimum) {
            throw new IllegalArgumentException(fieldName + " must be at least " + minimum);
        }
        return count;
    }

    public static final class Builder {

        private final UUID findingId;
        private QueryFingerprint parentFingerprint;
        private QueryFingerprint repeatedFingerprint;
        private QueryCount parentScopeCount;
        private QueryCount repeatedExecutionCount;
        private SourceLocation sourceLocation;
        private ExecutionContext executionContext;
        private QueryExecution representativeExecution;
        private Confidence confidence;
        private Severity severity;

        private Builder(UUID findingId) {
            this.findingId = Objects.requireNonNull(findingId, "findingId");
        }

        public Builder parentFingerprint(QueryFingerprint parentFingerprint) {
            this.parentFingerprint = parentFingerprint;
            return this;
        }

        public Builder repeatedFingerprint(QueryFingerprint repeatedFingerprint) {
            this.repeatedFingerprint = repeatedFingerprint;
            return this;
        }

        public Builder parentScopeCount(QueryCount parentScopeCount) {
            this.parentScopeCount = parentScopeCount;
            return this;
        }

        public Builder repeatedExecutionCount(QueryCount repeatedExecutionCount) {
            this.repeatedExecutionCount = repeatedExecutionCount;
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

        public Builder representativeExecution(QueryExecution representativeExecution) {
            this.representativeExecution = representativeExecution;
            return this;
        }

        public Builder confidence(Confidence confidence) {
            this.confidence = confidence;
            return this;
        }

        public Builder severity(Severity severity) {
            this.severity = severity;
            return this;
        }

        public NPlusOneFinding build() {
            return new NPlusOneFinding(
                    findingId,
                    parentFingerprint,
                    repeatedFingerprint,
                    parentScopeCount,
                    repeatedExecutionCount,
                    sourceLocation,
                    executionContext,
                    representativeExecution,
                    confidence,
                    severity
            );
        }
    }
}
