package io.github.kunalrathod20.nplusone.hibernate.observation;

import io.github.kunalrathod20.nplusone.domain.execution.OperationId;
import io.github.kunalrathod20.nplusone.domain.query.QueryExecution;

import java.util.List;

/**
 * Collects {@link QueryExecution} instances observed on the current thread.
 */
public interface QueryObservationCollector {

    void record(QueryExecution execution);

    /**
     * @return all query observations recorded on the current thread
     */
    List<QueryExecution> observations();

    /**
     * @return observations associated with the given operation id
     */
    List<QueryExecution> observationsFor(OperationId operationId);

    /**
     * @return observations that were recorded without an active execution context
     */
    List<QueryExecution> unscopedObservations();

    void clear();
}
