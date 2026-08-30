package io.github.kunalrathod20.nplusone.hibernate.observation;

import io.github.kunalrathod20.nplusone.domain.execution.ContextKind;
import io.github.kunalrathod20.nplusone.domain.execution.ExecutionContext;
import io.github.kunalrathod20.nplusone.domain.execution.ExecutionContextManager;
import io.github.kunalrathod20.nplusone.domain.execution.OperationId;
import io.github.kunalrathod20.nplusone.domain.query.QueryExecution;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ThreadLocalQueryObservationCollectorTest {

    private final ThreadLocalQueryObservationCollector collector = new ThreadLocalQueryObservationCollector();
    private final ExecutionContextManager manager = new ExecutionContextManager();

    @AfterEach
    void tearDown() {
        collector.remove();
        manager.clear();
    }

    @Test
    void recordsAndReturnsObservations() {
        QueryExecution execution = QueryExecution.of(
                UUID.randomUUID(),
                Instant.now(),
                "select 1"
        );

        collector.record(execution);

        assertThat(collector.observations()).containsExactly(execution);
    }

    @Test
    void filtersObservationsByOperationId() {
        ExecutionContext firstContext = ExecutionContext.begin(ContextKind.TEST, "first");
        ExecutionContext secondContext = ExecutionContext.begin(ContextKind.TEST, "second");

        QueryExecution first = scopedExecution(firstContext, "select 1");
        QueryExecution second = scopedExecution(secondContext, "select 2");
        QueryExecution unscoped = QueryExecution.of(UUID.randomUUID(), Instant.now(), "select 3");

        collector.record(first);
        collector.record(second);
        collector.record(unscoped);

        assertThat(collector.observationsFor(firstContext.operationId())).containsExactly(first);
        assertThat(collector.observationsFor(secondContext.operationId())).containsExactly(second);
        assertThat(collector.unscopedObservations()).containsExactly(unscoped);
    }

    @Test
    void clearRemovesObservations() {
        collector.record(QueryExecution.of(UUID.randomUUID(), Instant.now(), "select 1"));

        collector.clear();

        assertThat(collector.observations()).isEmpty();
    }

    @Test
    void exposesImmutableObservationList() {
        collector.record(QueryExecution.of(UUID.randomUUID(), Instant.now(), "select 1"));

        assertThat(collector.observations()).isUnmodifiable();
    }

    private static QueryExecution scopedExecution(ExecutionContext context, String sql) {
        return QueryExecution.builder(UUID.randomUUID(), Instant.now(), sql)
                .executionContext(context)
                .build();
    }
}
