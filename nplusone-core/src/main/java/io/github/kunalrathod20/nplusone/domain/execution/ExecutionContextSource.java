package io.github.kunalrathod20.nplusone.domain.execution;

import java.util.Optional;

/**
 * Provides access to the active {@link ExecutionContext} for the current thread.
 */
public interface ExecutionContextSource {

    /**
     * @return the active execution context when a logical operation is in progress
     */
    Optional<ExecutionContext> current();
}
