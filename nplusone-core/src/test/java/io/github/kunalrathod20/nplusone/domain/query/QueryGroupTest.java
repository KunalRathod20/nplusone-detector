package io.github.kunalrathod20.nplusone.domain.query;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class QueryGroupTest {

    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");
    private static final QueryFingerprint FINGERPRINT = QueryFingerprint.of("select * from product where id = ?");

    @Test
    void groupsExecutionsByFingerprint() {
        QueryExecution first = executionWithFingerprint("select * from product where id = 1");
        QueryExecution second = executionWithFingerprint("select * from product where id = 2");

        QueryGroup group = new QueryGroup(FINGERPRINT, List.of(first, second));

        assertThat(group.fingerprint()).isEqualTo(FINGERPRINT);
        assertThat(group.executionCount().value()).isEqualTo(2);
        assertThat(group.representativeSql()).isEqualTo("select * from product where id = 1");
    }

    @Test
    void allowsExecutionsWithoutAssignedFingerprint() {
        QueryExecution execution = QueryExecution.of(UUID.randomUUID(), NOW, "select * from product where id = 1");

        QueryGroup group = new QueryGroup(FINGERPRINT, List.of(execution));

        assertThat(group.executionCount().value()).isEqualTo(1);
    }

    @Test
    void rejectsEmptyExecutions() {
        assertThatThrownBy(() -> new QueryGroup(FINGERPRINT, List.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("empty");
    }

    @Test
    void rejectsMismatchedExecutionFingerprint() {
        QueryExecution execution = QueryExecution.builder(UUID.randomUUID(), NOW, "select 1")
                .fingerprint(QueryFingerprint.of("other"))
                .build();

        assertThatThrownBy(() -> new QueryGroup(FINGERPRINT, List.of(execution)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("fingerprint");
    }

    @Test
    void executionsListIsImmutable() {
        QueryExecution execution = executionWithFingerprint("select * from product where id = 1");
        QueryGroup group = new QueryGroup(FINGERPRINT, List.of(execution));

        assertThatThrownBy(() -> group.executions().add(execution))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    private static QueryExecution executionWithFingerprint(String sql) {
        return QueryExecution.builder(UUID.randomUUID(), NOW, sql)
                .fingerprint(FINGERPRINT)
                .build();
    }
}
