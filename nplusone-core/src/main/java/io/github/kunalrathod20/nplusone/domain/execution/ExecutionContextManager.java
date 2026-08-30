package io.github.kunalrathod20.nplusone.domain.execution;

import java.util.Objects;
import java.util.Optional;

/**
 * Manages the lifecycle of thread-bound {@link ExecutionContext} instances.
 * <p>
 * Only one active execution context is permitted per thread. Nested scopes are
 * intentionally unsupported so that all queries within a logical operation share
 * one correlation boundary.
 */
public final class ExecutionContextManager implements ExecutionContextSource, AutoCloseable {

    private final ThreadLocal<ExecutionContext> activeContext = new ThreadLocal<>();

    /**
     * Opens a new execution scope for the supplied context on the current thread.
     *
     * @throws IllegalStateException when an execution scope is already active on this thread
     */
    public ExecutionScope open(ExecutionContext context) {
        Objects.requireNonNull(context, "context");
        if (activeContext.get() != null) {
            throw new IllegalStateException("nested execution scopes are not supported on the same thread");
        }
        activeContext.set(context);
        return new ExecutionScope(this, context.operationId());
    }

    /**
     * Opens a scope using a newly created execution context.
     */
    public ExecutionScope open(ContextKind kind, String operationLabel) {
        return open(ExecutionContext.begin(kind, operationLabel));
    }

    @Override
    public Optional<ExecutionContext> current() {
        return Optional.ofNullable(activeContext.get());
    }

    /**
     * @return {@code true} when a logical operation is active on the current thread
     */
    public boolean isActive() {
        return activeContext.get() != null;
    }

    void closeScope(OperationId expectedOperationId) {
        ExecutionContext current = activeContext.get();
        if (current == null) {
            throw new IllegalStateException("no active execution scope to close");
        }
        if (!current.operationId().equals(expectedOperationId)) {
            throw new IllegalStateException("execution scope operation id mismatch");
        }
        activeContext.remove();
    }

    /**
     * Removes any active context from the current thread.
     * <p>
     * Prefer closing an {@link ExecutionScope} so lifecycle remains explicit.
     */
    public void clear() {
        activeContext.remove();
    }

    @Override
    public void close() {
        clear();
    }
}
