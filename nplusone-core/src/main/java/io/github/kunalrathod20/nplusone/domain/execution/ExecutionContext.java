package io.github.kunalrathod20.nplusone.domain.execution;

import java.time.Instant;
import java.util.Objects;

/**
 * Identifies a logical operation during which one or more queries may execute.
 * <p>
 * This is intentionally transport-agnostic. An HTTP request, background job,
 * or test run can all be represented without coupling the core to a web framework.
 */
public record ExecutionContext(
        OperationId operationId,
        Instant startedAt,
        ContextKind kind,
        String operationLabel
) {

    public ExecutionContext {
        Objects.requireNonNull(operationId, "operationId");
        Objects.requireNonNull(startedAt, "startedAt");
        Objects.requireNonNull(kind, "kind");
    }

    /**
     * Creates a new execution context with a generated operation id and current timestamp.
     */
    public static ExecutionContext begin(ContextKind kind) {
        return begin(kind, null);
    }

    /**
     * Creates a new execution context with a generated operation id and current timestamp.
     *
     * @param operationLabel optional human-readable label such as a method or job name
     */
    public static ExecutionContext begin(ContextKind kind, String operationLabel) {
        return new ExecutionContext(OperationId.generate(), Instant.now(), kind, operationLabel);
    }
}
