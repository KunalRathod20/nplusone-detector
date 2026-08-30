package io.github.kunalrathod20.nplusone.domain.query;

import io.github.kunalrathod20.nplusone.domain.ExecutionDuration;
import io.github.kunalrathod20.nplusone.domain.SourceLocation;
import io.github.kunalrathod20.nplusone.domain.execution.ContextKind;
import io.github.kunalrathod20.nplusone.domain.execution.ExecutionContext;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class QueryExecutionTest {

    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");

    @Test
    void createsMinimalExecution() {
        UUID id = UUID.randomUUID();
        QueryExecution execution = QueryExecution.of(id, NOW, "select * from orders");

        assertThat(execution.executionId()).isEqualTo(id);
        assertThat(execution.sql()).isEqualTo("select * from orders");
        assertThat(execution.fingerprint()).isNull();
        assertThat(execution.sourceLocation()).isEqualTo(SourceLocation.unknown());
        assertThat(execution.parameters()).isEmpty();
    }

    @Test
    void builderPopulatesOptionalFields() {
        UUID id = UUID.randomUUID();
        QueryFingerprint fingerprint = QueryFingerprint.of("fp-orders");
        SourceLocation location = new SourceLocation("com.example.OrderService", "getOrders", "OrderService.java", 42);
        ExecutionContext context = ExecutionContext.begin(ContextKind.HTTP_REQUEST, "GET /orders");

        QueryExecution execution = QueryExecution.builder(id, NOW, "select * from orders")
                .fingerprint(fingerprint)
                .duration(ExecutionDuration.ofMillis(12))
                .sourceLocation(location)
                .executionContext(context)
                .parameters(List.of("1", "2"))
                .build();

        assertThat(execution.fingerprint()).isEqualTo(fingerprint);
        assertThat(execution.duration().toMillis()).isEqualTo(12);
        assertThat(execution.sourceLocation()).isEqualTo(location);
        assertThat(execution.executionContext()).isEqualTo(context);
        assertThat(execution.operationId()).isEqualTo(context.operationId());
        assertThat(execution.parameters()).containsExactly("1", "2");
    }

    @Test
    void rejectsBlankSql() {
        assertThatThrownBy(() -> QueryExecution.of(UUID.randomUUID(), NOW, " "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("sql");
    }

    @Test
    void equalityIsBasedOnExecutionId() {
        UUID id = UUID.randomUUID();
        QueryExecution left = QueryExecution.of(id, NOW, "select 1");
        QueryExecution right = QueryExecution.of(id, NOW, "select 2");

        assertThat(left).isEqualTo(right);
    }

    @Test
    void differentIdsAreNotEqual() {
        QueryExecution left = QueryExecution.of(UUID.randomUUID(), NOW, "select 1");
        QueryExecution right = QueryExecution.of(UUID.randomUUID(), NOW, "select 1");

        assertThat(left).isNotEqualTo(right);
    }

    @Test
    void parametersListIsImmutable() {
        QueryExecution execution = QueryExecution.builder(UUID.randomUUID(), NOW, "select 1")
                .parameters(List.of("a"))
                .build();

        assertThatThrownBy(() -> execution.parameters().add("b"))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
