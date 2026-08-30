package io.github.kunalrathod20.nplusone.hibernate.observation;

import io.github.kunalrathod20.nplusone.domain.execution.OperationId;
import io.github.kunalrathod20.nplusone.domain.query.QueryExecution;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Thread-local collector that stores observed queries for the current thread.
 * <p>
 * Queries remain associated with their {@link OperationId} through the immutable
 * {@link QueryExecution#executionContext()} captured at observation time.
 */
public final class ThreadLocalQueryObservationCollector implements QueryObservationCollector {

    private final ThreadLocal<List<QueryExecution>> observations =
            ThreadLocal.withInitial(ArrayList::new);

    @Override
    public void record(QueryExecution execution) {
        observations.get().add(Objects.requireNonNull(execution, "execution"));
    }

    @Override
    public List<QueryExecution> observations() {
        return List.copyOf(observations.get());
    }

    @Override
    public List<QueryExecution> observationsFor(OperationId operationId) {
        Objects.requireNonNull(operationId, "operationId");
        return observations().stream()
                .filter(QueryExecution::isScoped)
                .filter(execution -> operationId.equals(execution.operationId()))
                .toList();
    }

    @Override
    public List<QueryExecution> unscopedObservations() {
        return observations().stream()
                .filter(execution -> !execution.isScoped())
                .toList();
    }

    @Override
    public void clear() {
        observations.get().clear();
    }

    /**
     * Removes the thread-local list. Useful in thread-pool environments after a test or request.
     */
    public void remove() {
        observations.remove();
    }
}
