package io.github.kunalrathod20.nplusone.hibernate.observation;

import org.hibernate.resource.jdbc.spi.StatementInspector;

import java.time.Instant;
import java.util.Objects;

/**
 * Hibernate {@link StatementInspector} that converts observed SQL into core {@link io.github.kunalrathod20.nplusone.domain.query.QueryExecution}
 * events and forwards them to a {@link QueryObserver}.
 * <p>
 * This class performs observation only. It does not detect N+1 patterns or normalize SQL.
 */
public final class HibernateStatementInspector implements StatementInspector {

    private final QueryObserver observer;
    private final ObservedQueryFactory observedQueryFactory;

    public HibernateStatementInspector(QueryObserver observer, ObservedQueryFactory observedQueryFactory) {
        this.observer = Objects.requireNonNull(observer, "observer");
        this.observedQueryFactory = Objects.requireNonNull(observedQueryFactory, "observedQueryFactory");
    }

    @Override
    public String inspect(String sql) {
        if (sql != null && !sql.isBlank()) {
            observer.onQueryObserved(observedQueryFactory.create(sql, Instant.now()));
        }
        return sql;
    }
}
