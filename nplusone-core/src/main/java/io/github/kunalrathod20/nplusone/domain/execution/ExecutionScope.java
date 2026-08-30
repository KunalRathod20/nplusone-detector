package io.github.kunalrathod20.nplusone.domain.execution;

import java.util.Objects;

/**
 * Represents an active logical operation on the current thread.
 * <p>
 * Closing the scope clears the active execution context. Prefer try-with-resources
 * to avoid leaking correlation state.
 */
public final class ExecutionScope implements AutoCloseable {

    private final ExecutionContextManager manager;
    private final OperationId operationId;
    private boolean closed;

    ExecutionScope(ExecutionContextManager manager, OperationId operationId) {
        this.manager = Objects.requireNonNull(manager, "manager");
        this.operationId = Objects.requireNonNull(operationId, "operationId");
    }

    public OperationId operationId() {
        return operationId;
    }

    @Override
    public void close() {
        if (closed) {
            return;
        }
        manager.closeScope(operationId);
        closed = true;
    }
}
