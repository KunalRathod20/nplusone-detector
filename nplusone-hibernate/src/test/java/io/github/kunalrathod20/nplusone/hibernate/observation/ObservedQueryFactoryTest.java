package io.github.kunalrathod20.nplusone.hibernate.observation;

import io.github.kunalrathod20.nplusone.domain.execution.ContextKind;
import io.github.kunalrathod20.nplusone.domain.execution.ExecutionContext;
import io.github.kunalrathod20.nplusone.domain.execution.ExecutionContextManager;
import io.github.kunalrathod20.nplusone.domain.query.QueryExecution;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ObservedQueryFactoryTest {

    private final ExecutionContextManager manager = new ExecutionContextManager();
    private final ObservedQueryFactory factory = new ObservedQueryFactory(manager);

    @AfterEach
    void tearDown() {
        manager.clear();
    }

    @Test
    void createsScopedQueryExecution() {
        ExecutionContext context = ExecutionContext.begin(ContextKind.TEST, "loadOrders");
        StackTraceElement[] stackTrace = {
                new StackTraceElement(
                        "io.github.kunalrathod20.nplusone.example.service.OrderService",
                        "loadOrderProductNames",
                        "OrderService.java",
                        42
                )
        };

        QueryExecution execution;
        try (var scope = manager.open(context)) {
            execution = factory.create(
                    "select * from product where id = 1",
                    Instant.parse("2026-01-01T00:00:00Z"),
                    stackTrace
            );
        }

        assertThat(execution.sql()).isEqualTo("select * from product where id = 1");
        assertThat(execution.hasFingerprint()).isTrue();
        assertThat(execution.fingerprint().normalizedSql()).isEqualTo("select * from product where id = ?");
        assertThat(execution.executionContext()).isEqualTo(context);
        assertThat(execution.operationId()).isEqualTo(context.operationId());
        assertThat(execution.isScoped()).isTrue();
        assertThat(execution.sourceLocation().lineNumber()).isEqualTo(42);
    }

    @Test
    void createsUnscopedQueryExecutionWhenNoActiveContext() {
        QueryExecution execution = factory.create("select 1", Instant.now(), new StackTraceElement[0]);

        assertThat(execution.executionContext()).isNull();
        assertThat(execution.isScoped()).isFalse();
    }

    @Test
    void rejectsBlankSql() {
        assertThatThrownBy(() -> factory.create(" ", Instant.now(), new StackTraceElement[0]))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("sql");
    }
}
