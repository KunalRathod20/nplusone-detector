package io.github.kunalrathod20.nplusone.domain.finding;

import io.github.kunalrathod20.nplusone.domain.QueryCount;
import io.github.kunalrathod20.nplusone.domain.SourceLocation;
import io.github.kunalrathod20.nplusone.domain.execution.ExecutionContext;
import io.github.kunalrathod20.nplusone.domain.query.QueryFingerprint;

import java.util.Objects;
import java.util.UUID;

/**
 * Represents a detected N+1 query pattern in the domain model.
 * <p>
 * This type captures the finding itself. Human-readable reporting and fix
 * suggestions are produced by later diagnostic and presentation layers.
 */
public final class NPlusOneFinding {

    private final UUID findingId;
    private final QueryFingerprint parentFingerprint;
    private final QueryFingerprint repeatedFingerprint;
    private final QueryCount parentRowCount;
    private final QueryCount repeatedExecutionCount;
    private final SourceLocation sourceLocation;
    private final ExecutionContext executionContext;
    private final Severity severity;

    public NPlusOneFinding(
            UUID findingId,
            QueryFingerprint parentFingerprint,
            QueryFingerprint repeatedFingerprint,
            QueryCount parentRowCount,
            QueryCount repeatedExecutionCount,
            SourceLocation sourceLocation,
            ExecutionContext executionContext,
            Severity severity
    ) {
        this.findingId = Objects.requireNonNull(findingId, "findingId");
        this.parentFingerprint = Objects.requireNonNull(parentFingerprint, "parentFingerprint");
        this.repeatedFingerprint = Objects.requireNonNull(repeatedFingerprint, "repeatedFingerprint");
        if (parentFingerprint.equals(repeatedFingerprint)) {
            throw new IllegalArgumentException("parent and repeated fingerprints must differ");
        }
        this.parentRowCount = requirePositive(parentRowCount, "parentRowCount");
        this.repeatedExecutionCount = requireAtLeast(repeatedExecutionCount, 2, "repeatedExecutionCount");
        this.sourceLocation = sourceLocation != null ? sourceLocation : SourceLocation.unknown();
        this.executionContext = executionContext;
        this.severity = Objects.requireNonNull(severity, "severity");
    }

    public UUID findingId() {
        return findingId;
    }

    public QueryFingerprint parentFingerprint() {
        return parentFingerprint;
    }

    public QueryFingerprint repeatedFingerprint() {
        return repeatedFingerprint;
    }

    public QueryCount parentRowCount() {
        return parentRowCount;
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
}
