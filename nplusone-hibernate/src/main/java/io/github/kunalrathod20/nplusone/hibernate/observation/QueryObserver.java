package io.github.kunalrathod20.nplusone.hibernate.observation;

import io.github.kunalrathod20.nplusone.domain.query.QueryExecution;

/**
 * Receives observed database query executions from Hibernate integrations.
 * <p>
 * Implementations must not perform N+1 detection. They only consume
 * {@link QueryExecution} events produced by the observation layer.
 */
@FunctionalInterface
public interface QueryObserver {

    void onQueryObserved(QueryExecution execution);
}
