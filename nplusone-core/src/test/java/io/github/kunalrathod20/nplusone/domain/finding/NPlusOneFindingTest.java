package io.github.kunalrathod20.nplusone.domain.finding;

import io.github.kunalrathod20.nplusone.domain.QueryCount;
import io.github.kunalrathod20.nplusone.domain.SourceLocation;
import io.github.kunalrathod20.nplusone.domain.execution.ContextKind;
import io.github.kunalrathod20.nplusone.domain.execution.ExecutionContext;
import io.github.kunalrathod20.nplusone.domain.query.QueryExecution;
import io.github.kunalrathod20.nplusone.domain.query.QueryFingerprint;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NPlusOneFindingTest {

    private static final QueryFingerprint PARENT = QueryFingerprint.of("select * from orders");
    private static final QueryFingerprint CHILD = QueryFingerprint.of("select * from product where id = ?");

    @Test
    void createsFindingWithBuilder() {
        ExecutionContext context = ExecutionContext.begin(ContextKind.TEST, "loadOrders");
        QueryExecution representative = QueryExecution.of(
                UUID.randomUUID(),
                Instant.parse("2026-01-01T00:00:00Z"),
                "select * from product where id = 1"
        );

        NPlusOneFinding finding = NPlusOneFinding.builder(UUID.randomUUID())
                .parentFingerprint(PARENT)
                .repeatedFingerprint(CHILD)
                .parentScopeCount(QueryCount.of(3))
                .repeatedExecutionCount(QueryCount.of(3))
                .sourceLocation(new SourceLocation("com.example.OrderService", "getOrders", "OrderService.java", 42))
                .executionContext(context)
                .representativeExecution(representative)
                .confidence(Confidence.HIGH)
                .severity(Severity.HIGH)
                .build();

        assertThat(finding.parentScopeCount().value()).isEqualTo(3);
        assertThat(finding.repeatedExecutionCount().value()).isEqualTo(3);
        assertThat(finding.totalQueryCount().value()).isEqualTo(4);
        assertThat(finding.operationId()).isEqualTo(context.operationId());
        assertThat(finding.representativeExecution()).isEqualTo(representative);
        assertThat(finding.confidence()).isEqualTo(Confidence.HIGH);
        assertThat(finding.sourceLocation().isKnown()).isTrue();
    }

    @Test
    void defaultsSourceLocationToUnknown() {
        NPlusOneFinding finding = NPlusOneFinding.builder(UUID.randomUUID())
                .parentFingerprint(PARENT)
                .repeatedFingerprint(CHILD)
                .parentScopeCount(QueryCount.of(10))
                .repeatedExecutionCount(QueryCount.of(10))
                .confidence(Confidence.MEDIUM)
                .severity(Severity.MEDIUM)
                .build();

        assertThat(finding.sourceLocation()).isEqualTo(SourceLocation.unknown());
        assertThat(finding.operationId()).isNull();
        assertThat(finding.representativeExecution()).isNull();
    }

    @Test
    void rejectsIdenticalFingerprints() {
        assertThatThrownBy(() -> NPlusOneFinding.builder(UUID.randomUUID())
                .parentFingerprint(PARENT)
                .repeatedFingerprint(PARENT)
                .parentScopeCount(QueryCount.of(10))
                .repeatedExecutionCount(QueryCount.of(10))
                .confidence(Confidence.LOW)
                .severity(Severity.LOW)
                .build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must differ");
    }

    @Test
    void requiresAtLeastTwoRepeatedExecutions() {
        assertThatThrownBy(() -> NPlusOneFinding.builder(UUID.randomUUID())
                .parentFingerprint(PARENT)
                .repeatedFingerprint(CHILD)
                .parentScopeCount(QueryCount.of(10))
                .repeatedExecutionCount(QueryCount.of(1))
                .confidence(Confidence.LOW)
                .severity(Severity.LOW)
                .build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("repeatedExecutionCount");
    }

    @Test
    void requiresPositiveParentScopeCount() {
        assertThatThrownBy(() -> NPlusOneFinding.builder(UUID.randomUUID())
                .parentFingerprint(PARENT)
                .repeatedFingerprint(CHILD)
                .parentScopeCount(QueryCount.zero())
                .repeatedExecutionCount(QueryCount.of(2))
                .confidence(Confidence.LOW)
                .severity(Severity.LOW)
                .build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("parentScopeCount");
    }

    @Test
    void requiresConfidence() {
        assertThatThrownBy(() -> NPlusOneFinding.builder(UUID.randomUUID())
                .parentFingerprint(PARENT)
                .repeatedFingerprint(CHILD)
                .parentScopeCount(QueryCount.of(2))
                .repeatedExecutionCount(QueryCount.of(2))
                .severity(Severity.LOW)
                .build())
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("confidence");
    }

    @Test
    void requiresSeverity() {
        assertThatThrownBy(() -> NPlusOneFinding.builder(UUID.randomUUID())
                .parentFingerprint(PARENT)
                .repeatedFingerprint(CHILD)
                .parentScopeCount(QueryCount.of(2))
                .repeatedExecutionCount(QueryCount.of(2))
                .confidence(Confidence.LOW)
                .build())
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("severity");
    }

    @Test
    void equalityIsBasedOnFindingId() {
        UUID id = UUID.randomUUID();
        NPlusOneFinding left = NPlusOneFinding.builder(id)
                .parentFingerprint(PARENT)
                .repeatedFingerprint(CHILD)
                .parentScopeCount(QueryCount.of(2))
                .repeatedExecutionCount(QueryCount.of(2))
                .confidence(Confidence.LOW)
                .severity(Severity.LOW)
                .build();
        NPlusOneFinding right = NPlusOneFinding.builder(id)
                .parentFingerprint(PARENT)
                .repeatedFingerprint(CHILD)
                .parentScopeCount(QueryCount.of(3))
                .repeatedExecutionCount(QueryCount.of(3))
                .confidence(Confidence.HIGH)
                .severity(Severity.HIGH)
                .build();

        assertThat(left).isEqualTo(right);
    }
}
