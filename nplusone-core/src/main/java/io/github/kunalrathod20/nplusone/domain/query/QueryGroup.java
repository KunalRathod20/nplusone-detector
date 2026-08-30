package io.github.kunalrathod20.nplusone.domain.query;

import io.github.kunalrathod20.nplusone.domain.QueryCount;
import io.github.kunalrathod20.nplusone.domain.execution.ExecutionContext;

import java.util.List;
import java.util.Objects;

/**
 * A set of query executions sharing the same structural fingerprint.
 * <p>
 * Grouping logic belongs to a future analysis phase. This type only represents
 * the grouped result in the domain model.
 */
public final class QueryGroup {

    private final QueryFingerprint fingerprint;
    private final List<QueryExecution> executions;
    private final ExecutionContext executionContext;

    public QueryGroup(
            QueryFingerprint fingerprint,
            List<QueryExecution> executions,
            ExecutionContext executionContext
    ) {
        this.fingerprint = Objects.requireNonNull(fingerprint, "fingerprint");
        this.executions = List.copyOf(Objects.requireNonNull(executions, "executions"));
        if (this.executions.isEmpty()) {
            throw new IllegalArgumentException("executions must not be empty");
        }
        for (QueryExecution execution : this.executions) {
            if (execution.fingerprint() != null && !execution.fingerprint().equals(fingerprint)) {
                throw new IllegalArgumentException(
                        "execution " + execution.executionId() + " fingerprint does not match group fingerprint"
                );
            }
        }
        this.executionContext = executionContext;
    }

    public QueryGroup(QueryFingerprint fingerprint, List<QueryExecution> executions) {
        this(fingerprint, executions, null);
    }

    public QueryFingerprint fingerprint() {
        return fingerprint;
    }

    public List<QueryExecution> executions() {
        return executions;
    }

    public QueryCount executionCount() {
        return QueryCount.of(executions.size());
    }

    /**
     * @return shared logical operation context when all executions belong to one operation
     */
    public ExecutionContext executionContext() {
        return executionContext;
    }

    /**
     * @return SQL from the first execution in the group
     */
    public String representativeSql() {
        return executions.getFirst().sql();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof QueryGroup that)) {
            return false;
        }
        return fingerprint.equals(that.fingerprint)
                && executions.equals(that.executions)
                && Objects.equals(executionContext, that.executionContext);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fingerprint, executions, executionContext);
    }
}
